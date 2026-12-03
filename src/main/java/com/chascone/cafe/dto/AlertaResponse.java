package com.chascone.cafe.dto;

import com.chascone.cafe.model.AlertaStock;

public record AlertaResponse(
        Long id,
        Long productoId,
        String producto,
        Integer stock,
        Integer stockCritico,
        String vendedor,
        String estado,
        String fecha,
        String fechaISO) {

    public static AlertaResponse from(AlertaStock alerta) {
        return new AlertaResponse(
                alerta.getId(),
                alerta.getProductoId(),
                alerta.getProducto(),
                alerta.getStock(),
                alerta.getStockCritico(),
                alerta.getVendedor(),
                alerta.getEstado(),
                alerta.getFecha(),
                alerta.getFechaISO());
    }
}
