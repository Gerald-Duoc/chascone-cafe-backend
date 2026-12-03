package com.chascone.cafe.dto;

import java.util.List;

/**
 * Respuesta de /api/auth/login y /api/auth/register. Mantiene el formato del
 * Kit Seguridad (token, nombre, correo, roles) y agrega el objeto "usuario"
 * que consume el frontend React para restaurar la sesion.
 */
public record AuthResponse(
        String token,
        String nombre,
        String correo,
        List<String> roles,
        UsuarioResponse usuario) {
}
