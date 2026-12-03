package com.chascone.cafe.dto;

/**
 * Solicitud de alerta de stock. El servidor verifica que el producto exista y
 * que su stock este en nivel critico antes de registrar la alerta.
 */
public record AlertaRequest(
        Long productoId,
        String vendedor) {
}
