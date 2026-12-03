package com.chascone.cafe.dto;

public record LoginRequest(
        String correo,
        String password) {
}
