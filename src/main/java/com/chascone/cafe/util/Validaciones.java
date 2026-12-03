package com.chascone.cafe.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Reglas de negocio compartidas para validar usuarios. Replican en el servidor
 * las mismas validaciones que ya hacia el frontend (RUN modulo 11, dominios de
 * correo permitidos, edad minima, largo de contrasena).
 */
public final class Validaciones {

    public static final List<String> DOMINIOS_PERMITIDOS = List.of(
            "@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    public static final int PASSWORD_MIN = 6;
    public static final int PASSWORD_MAX = 20;

    private Validaciones() {
    }

    public static boolean esBlanco(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public static String limpiarRun(String valor) {
        return valor == null ? "" : valor.replaceAll("[^0-9kK]", "").toUpperCase();
    }

    public static String calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }

    public static boolean runValido(String valor) {
        String limpio = limpiarRun(valor);
        if (limpio.length() < 2) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);
        if (!cuerpo.matches("\\d+")) {
            return false;
        }
        if (cuerpo.length() > 8) {
            return false;
        }
        return calcularDv(cuerpo).equals(dv);
    }

    public static String formatearRun(String valor) {
        String limpio = limpiarRun(valor);
        if (limpio.length() < 2) {
            return limpio;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);

        StringBuilder sb = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            sb.insert(0, cuerpo.charAt(i));
            contador++;
            if (contador % 3 == 0 && i > 0) {
                sb.insert(0, '.');
            }
        }
        return sb + "-" + dv;
    }

    public static void validarRun(String valor) {
        if (esBlanco(valor)) {
            throw new IllegalArgumentException("El RUN es obligatorio.");
        }
        String limpio = limpiarRun(valor);
        if (limpio.length() < 8) {
            throw new IllegalArgumentException("El RUN debe tener 7 u 8 dígitos más el dígito verificador.");
        }
        if (!runValido(limpio)) {
            throw new IllegalArgumentException("El RUN no es válido. Revisa el dígito verificador.");
        }
    }

    public static void validarNombre(String valor, String etiqueta) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio.");
        }
        if (v.length() < 2) {
            throw new IllegalArgumentException(etiqueta + " debe tener al menos 2 caracteres.");
        }
        if (!v.matches("[A-Za-zÁÉÍÓÚÜÑáéíóúüñ\\s'-]+")) {
            throw new IllegalArgumentException(etiqueta + " solo puede contener letras.");
        }
    }

    public static void validarCorreo(String valor) {
        if (esBlanco(valor)) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }
        String v = valor.trim().toLowerCase();
        if (!v.matches("^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Ingresa un correo válido (ejemplo: nombre@duoc.cl).");
        }
        boolean permitido = DOMINIOS_PERMITIDOS.stream().anyMatch(v::endsWith);
        if (!permitido) {
            throw new IllegalArgumentException(
                    "Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com.");
        }
    }

    public static void validarPassword(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        if (valor.length() < PASSWORD_MIN) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos " + PASSWORD_MIN + " caracteres.");
        }
        if (valor.length() > PASSWORD_MAX) {
            throw new IllegalArgumentException(
                    "La contraseña no puede superar los " + PASSWORD_MAX + " caracteres.");
        }
        if (valor.matches(".*\\s.*")) {
            throw new IllegalArgumentException("La contraseña no puede contener espacios.");
        }
    }

    public static void validarFechaNacimiento(String valor, boolean obligatoria) {
        if (esBlanco(valor)) {
            if (obligatoria) {
                throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
            }
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ingresa una fecha válida.");
        }

        LocalDate hoy = LocalDate.now();
        if (fecha.isAfter(hoy)) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }

        int edad = Period.between(fecha, hoy).getYears();
        if (edad < 18) {
            throw new IllegalArgumentException("Debes tener al menos 18 años para registrarte.");
        }
        if (edad > 110) {
            throw new IllegalArgumentException("Revisa la fecha ingresada.");
        }
    }

    public static void validarTextoObligatorio(String valor, String etiqueta, int minimo) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio.");
        }
        if (v.length() < minimo) {
            throw new IllegalArgumentException(etiqueta + " debe tener al menos " + minimo + " caracteres.");
        }
    }
}
