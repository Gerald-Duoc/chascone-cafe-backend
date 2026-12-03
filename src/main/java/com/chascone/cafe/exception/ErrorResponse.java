package com.chascone.cafe.exception;

import java.time.OffsetDateTime;

public record ErrorResponse(
        int estado,
        String mensaje,
        String fecha) {

    public static ErrorResponse de(int estado, String mensaje) {
        return new ErrorResponse(estado, mensaje, OffsetDateTime.now().toString());
    }
}
