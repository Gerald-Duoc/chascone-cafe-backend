package com.chascone.cafe.dto;

/**
 * Datos que envia el formulario de registro publico. El rol siempre se asigna
 * en el servidor como ROLE_CLIENTE; nunca se acepta un rol enviado por el
 * navegador.
 */
public record RegisterRequest(
        String run,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String correo,
        String password,
        String fechaNacimiento,
        String region,
        String comuna,
        String direccion) {
}
