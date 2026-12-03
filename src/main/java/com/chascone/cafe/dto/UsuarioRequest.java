package com.chascone.cafe.dto;

/**
 * Datos que envia el panel de administracion al crear o editar usuarios.
 * A diferencia del registro publico, aqui si se permite indicar el rol.
 */
public record UsuarioRequest(
        String run,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String correo,
        String password,
        String fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        String rol) {
}
