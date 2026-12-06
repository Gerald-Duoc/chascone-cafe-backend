package com.chascone.cafe.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.AuthResponse;
import com.chascone.cafe.dto.LoginRequest;
import com.chascone.cafe.dto.RegisterRequest;
import com.chascone.cafe.dto.UsuarioResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.Rol;
import com.chascone.cafe.model.Usuario;
import com.chascone.cafe.repository.RolRepository;
import com.chascone.cafe.repository.UsuarioRepository;
import com.chascone.cafe.security.CustomUserDetailsService;
import com.chascone.cafe.security.JwtService;
import com.chascone.cafe.util.Fechas;
import com.chascone.cafe.util.Validaciones;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse registrar(RegisterRequest request) {
        Validaciones.validarRun(request.run());
        Validaciones.validarNombre(request.nombre(), "El nombre");
        Validaciones.validarNombre(request.apellidoPaterno(), "El apellido paterno");
        Validaciones.validarNombre(request.apellidoMaterno(), "El apellido materno");
        Validaciones.validarCorreo(request.correo());
        Validaciones.validarPassword(request.password());
        Validaciones.validarFechaNacimiento(request.fechaNacimiento(), true);
        Validaciones.validarTextoObligatorio(request.region(), "La región", 1);
        Validaciones.validarTextoObligatorio(request.comuna(), "La comuna", 1);
        Validaciones.validarTextoObligatorio(request.direccion(), "La dirección", 5);

        String correo = request.correo().trim().toLowerCase();
        String run = Validaciones.formatearRun(request.run());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
        if (usuarioRepository.existsByRut(run)) {
            throw new IllegalArgumentException("El RUT ya está registrado.");
        }

        Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Rol ROLE_CLIENTE no encontrado en la base de datos."));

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
        usuario.setDireccion(request.direccion().trim());
        usuario.setFechaRegistro(Fechas.legible());
        usuario.setRoles(new HashSet<>(List.of(rolCliente)));

        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String token = jwtService.generarToken(userDetails);

        return construirRespuesta(usuario, token);
    }

    public AuthResponse login(LoginRequest request) {
        if (Validaciones.esBlanco(request.correo()) || Validaciones.esBlanco(request.password())) {
            throw new IllegalArgumentException("Debes ingresar correo y contraseña.");
        }

        String correo = request.correo().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, request.password()));

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String token = jwtService.generarToken(userDetails);

        return construirRespuesta(usuario, token);
    }

    /**
     * Renueva el JWT de un usuario ya autenticado. El filtro de seguridad valida
     * la firma y la vigencia del token anterior antes de llegar aquí, por lo que
     * solo se emite un token nuevo para una identidad válida.
     */
    public AuthResponse renovarToken(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String token = jwtService.generarToken(userDetails);

        return construirRespuesta(usuario, token);
    }

    public UsuarioResponse usuarioActual(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        return UsuarioResponse.from(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario, String token) {
        List<String> roles = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .sorted()
                .toList();

        return new AuthResponse(
                token,
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                roles,
                UsuarioResponse.from(usuario));
    }
}
