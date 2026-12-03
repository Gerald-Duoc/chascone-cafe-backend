package com.chascone.cafe.dto;

import java.util.List;

import com.chascone.cafe.model.Rol;
import com.chascone.cafe.model.Usuario;

/**
 * Datos publicos del usuario. Se usa tanto en el login como en el CRUD de
 * administracion. El campo "rol" se entrega con el nombre visible que usa el
 * frontend (Administrador, Vendedor, Cliente) y "roles" con el formato de
 * Spring Security (ROLE_ADMIN, ROLE_VENDEDOR, ROLE_CLIENTE).
 */
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String correo,
        String fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        String fechaRegistro,
        String rol,
        List<String> roles) {

    public static UsuarioResponse from(Usuario usuario) {
        List<String> roles = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .sorted()
                .toList();

        String rol = "Cliente";
        if (roles.contains("ROLE_ADMIN")) {
            rol = "Administrador";
        } else if (roles.contains("ROLE_VENDEDOR")) {
            rol = "Vendedor";
        }

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getRut(),
                usuario.getNombre(),
                usuario.getApellidoPaterno(),
                usuario.getApellidoMaterno(),
                usuario.getCorreo(),
                usuario.getFechaNacimiento(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getDireccion(),
                usuario.getFechaRegistro(),
                rol,
                roles);
    }
}
