package com.chascone.cafe.util;

import java.util.Locale;

/**
 * Formatos de fecha usados por el frontend React.
 * "fecha"    -> texto legible, por ejemplo 01-12-2026, 18:30:00
 * "fechaISO" -> texto ISO para ordenar y filtrar por periodos
 */
public final class Fechas {

    private static final java.time.format.DateTimeFormatter FORMATO_LEGIBLE = java.time.format.DateTimeFormatter
            .ofPattern("dd-MM-yyyy, HH:mm:ss", Locale.of("es", "CL"));

    private Fechas() {
    }

    public static String legible() {
        return java.time.LocalDateTime.now().format(FORMATO_LEGIBLE);
    }

    public static String iso() {
        return java.time.OffsetDateTime.now().toString();
    }
}
