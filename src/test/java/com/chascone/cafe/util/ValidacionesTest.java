package com.chascone.cafe.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de las reglas de negocio compartidas del backend.
 * Cubren RUN modulo 11, correos permitidos, contrasena, edad y textos.
 */
class ValidacionesTest {

    @Test
    void calculaElDigitoVerificadorDelRun() {
        assertEquals("5", Validaciones.calcularDv("12345678"));
        assertEquals("K", Validaciones.calcularDv("6"));
    }

    @Test
    void limpiaYFormateaElRun() {
        assertEquals("123456785", Validaciones.limpiarRun("12.345.678-5"));
        assertEquals("12.345.678-5", Validaciones.formatearRun("123456785"));
    }

    @Test
    void aceptaRunValidoConPuntosYGuion() {
        assertTrue(Validaciones.runValido("12.345.678-5"));
        assertDoesNotThrow(() -> Validaciones.validarRun("12.345.678-5"));
    }

    @Test
    void rechazaRunConDigitoVerificadorIncorrecto() {
        assertFalse(Validaciones.runValido("12.345.678-4"));
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> Validaciones.validarRun("12.345.678-4"));
        assertTrue(error.getMessage().contains("no es valido") || error.getMessage().contains("no es válido"));
    }

    @Test
    void rechazaRunVacio() {
        assertThrows(IllegalArgumentException.class, () -> Validaciones.validarRun(" "));
    }

    @Test
    void aceptaLosDominiosPermitidos() {
        assertDoesNotThrow(() -> Validaciones.validarCorreo("alumno@duoc.cl"));
        assertDoesNotThrow(() -> Validaciones.validarCorreo("profesor@profesor.duoc.cl"));
        assertDoesNotThrow(() -> Validaciones.validarCorreo("persona@gmail.com"));
    }

    @Test
    void rechazaDominiosNoPermitidos() {
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarCorreo("persona@hotmail.com"));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarCorreo("correo-invalido"));
    }

    @Test
    void validaElLargoYLosEspaciosDeLaContrasena() {
        assertDoesNotThrow(() -> Validaciones.validarPassword("abc123"));
        assertThrows(IllegalArgumentException.class, () -> Validaciones.validarPassword("abc12"));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarPassword("abcdefghijklmnopqrstu"));
        assertThrows(IllegalArgumentException.class, () -> Validaciones.validarPassword("abc 123"));
    }

    @Test
    void exigeMayoriaDeEdadEnLaFechaDeNacimiento() {
        LocalDate adulto = LocalDate.now().minusYears(20);
        LocalDate menor = LocalDate.now().minusYears(17);

        assertDoesNotThrow(() -> Validaciones.validarFechaNacimiento(adulto.toString(), true));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarFechaNacimiento(menor.toString(), true));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarFechaNacimiento(LocalDate.now().plusDays(1).toString(), true));
    }

    @Test
    void validaNombresConAcentosYSinNumeros() {
        assertDoesNotThrow(() -> Validaciones.validarNombre("María José", "El nombre"));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarNombre("Usuario123", "El nombre"));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarNombre("", "El nombre"));
    }

    @Test
    void validaTextosObligatoriosConMinimo() {
        assertDoesNotThrow(() -> Validaciones.validarTextoObligatorio("Concepción", "La región", 3));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarTextoObligatorio("", "La región", 3));
        assertThrows(IllegalArgumentException.class,
                () -> Validaciones.validarTextoObligatorio("ab", "La región", 3));
    }
}
