package com.chascone.cafe.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.UsuarioRequest;
import com.chascone.cafe.dto.UsuarioResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.Rol;
import com.chascone.cafe.model.Usuario;
import com.chascone.cafe.repository.RolRepository;
import com.chascone.cafe.repository.UsuarioRepository;
import com.chascone.cafe.util.Fechas;
import com.chascone.cafe.util.Validaciones;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    public UsuarioResponse crear(UsuarioRequest request) {
        validarDatos(request, true);

        String correo = request.correo().trim().toLowerCase();
        String run = Validaciones.formatearRun(request.run());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado por otro usuario.");
        }
        if (usuarioRepository.existsByRut(run)) {
            throw new IllegalArgumentException("Ese RUN ya está registrado por otro usuario.");
        }

        Usuario usuario = new Usuario();
        usuario.setRut(run);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidoPaterno(request.apellidoPaterno().trim());
        usuario.setApellidoMaterno(request.apellidoMaterno().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setRegion(request.region());
        usuario.setComuna(request.comuna());
        usuario.setDireccion(request.direccion());
        usuario.setFechaRegistro(Fechas.legible());
        usuario.setRoles(new HashSet<>(Set.of(resolverRol(request.rol()))));

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);

        Validaciones.validarRun(request.run());
        Validaciones.validarNombre(request.nombre(), "El nombre");
        Validaciones.validarNombre(request.apellidoPaterno(), "El apellido paterno");
        Validaciones.validarNombre(request.apellidoMaterno(), "El apellido materno");
        Validaciones.validarCorreo(request.correo());
        Validaciones.validarFechaNacimiento(request.fechaNacimiento(), false);

        String correo = request.correo().trim().toLowerCase();
        String run = Validaciones.formatearRun(request.run());

        usuarioRepository.findByCorreo(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException("Ese correo ya está registrado por otro usuario.");
                });
        if (usuarioRepository.existsByRut(run) && !run.equals(usuario.getRut())) {
            throw new IllegalArgumentException("Ese RUN ya está registrado por otro usuario.");
        }

        usuario.setRut(run);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidoPaterno(request.apellidoPaterno().trim());
        usuario.setApellidoMaterno(request.apellidoMaterno().trim());
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setRegion(request.region());
        usuario.setComuna(request.comuna());
        usuario.setDireccion(request.direccion());

        // Si el formulario deja la contraseña vacía, se conserva la anterior.
        if (!Validaciones.esBlanco(request.password())) {
            Validaciones.validarPassword(request.password());
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        if (!Validaciones.esBlanco(request.rol())) {
            usuario.setRoles(new HashSet<>(Set.of(resolverRol(request.rol()))));
        }

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse cambiarRol(Long id, String rol) {
        Usuario usuario = buscar(id);
        asegurarAdminRestante(usuario, rol);
        usuario.setRoles(new HashSet<>(Set.of(resolverRol(rol))));
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public void eliminar(Long id, String correoActual) {
        Usuario usuario = buscar(id);

        if (usuario.getCorreo().equalsIgnoreCase(correoActual)) {
            throw new IllegalArgumentException("No puedes eliminar el usuario con el que iniciaste sesión.");
        }

        boolean esAdmin = usuario.getRoles().stream()
                .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getNombre()));
        if (esAdmin && usuarioRepository.countByRolesNombre("ROLE_ADMIN") <= 1) {
            throw new IllegalArgumentException("Debe existir al menos un administrador en el sistema.");
        }

        usuarioRepository.delete(usuario);
    }

    private void validarDatos(UsuarioRequest request, boolean passwordObligatoria) {
        Validaciones.validarRun(request.run());
        Validaciones.validarNombre(request.nombre(), "El nombre");
        Validaciones.validarNombre(request.apellidoPaterno(), "El apellido paterno");
        Validaciones.validarNombre(request.apellidoMaterno(), "El apellido materno");
        Validaciones.validarCorreo(request.correo());
        Validaciones.validarFechaNacimiento(request.fechaNacimiento(), false);
        if (passwordObligatoria) {
            Validaciones.validarPassword(request.password());
        }
    }

    private void asegurarAdminRestante(Usuario usuario, String nuevoRol) {
        boolean eraAdmin = usuario.getRoles().stream()
                .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getNombre()));
        boolean seguiraAdmin = "ROLE_ADMIN".equals(resolverRol(nuevoRol).getNombre());
        if (eraAdmin && !seguiraAdmin && usuarioRepository.countByRolesNombre("ROLE_ADMIN") <= 1) {
            throw new IllegalArgumentException("Debe existir al menos un administrador en el sistema.");
        }
    }

    private Rol resolverRol(String valor) {
        String entrada = Validaciones.esBlanco(valor) ? "Cliente" : valor.trim().toLowerCase();
        String nombre = switch (entrada) {
            case "administrador", "admin", "role_admin" -> "ROLE_ADMIN";
            case "vendedor", "role_vendedor" -> "ROLE_VENDEDOR";
            default -> "ROLE_CLIENTE";
        };

        return rolRepository.findByNombre(nombre)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado: " + nombre));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id " + id));
    }
}
