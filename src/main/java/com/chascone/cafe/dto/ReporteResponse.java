package com.chascone.cafe.dto;

import java.util.List;

public record ReporteResponse(
        int pedidos,
        float total,
        int unidades,
        float ticket,
        List<FilaReporte> filas) {

    public record FilaReporte(
            Long id,
            String nombre,
            int unidades,
            float ingreso) {
    }
}
