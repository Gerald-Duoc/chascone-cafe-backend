package com.chascone.cafe.dto;

public record MensajeRequest(
        String nombre,
        String correo,
        String mensaje,
        String usuario) {
}
