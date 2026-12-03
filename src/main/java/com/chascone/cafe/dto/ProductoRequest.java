package com.chascone.cafe.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * Cuerpo para crear o actualizar un producto. Acepta "img" como alias de
 * "urlImagen" para mantener compatibilidad con el formulario React existente.
 */
public record ProductoRequest(
        String codigo,
        String nombre,
        String categoria,
        String descripcion,
        Float precio,
        Integer stock,
        Integer stockCritico,
        @JsonAlias("img") String urlImagen,
        String altImagen) {
}
