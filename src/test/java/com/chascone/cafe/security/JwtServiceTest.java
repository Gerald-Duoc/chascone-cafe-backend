package com.chascone.cafe.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Pruebas de generacion y verificacion de JWT con JJWT. No levantan Spring:
 * validan el servicio de forma aislada, igual que el Kit Seguridad.
 */
class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails usuario;

    @BeforeEach
    void preparar() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey",
                "chascone_cafe_clave_de_pruebas_con_mas_de_32_caracteres_2026");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 86_400_000L);

        usuario = new User(
                "admin@duoc.cl",
                "clave-encriptada",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    void generaUnTokenConElCorreoDelUsuario() {
        String token = jwtService.generarToken(usuario);

        assertNotNull(token);
        assertEquals("admin@duoc.cl", jwtService.extraerCorreo(token));
        assertTrue(jwtService.esTokenValido(token, usuario));
    }

    @Test
    void rechazaUnTokenExpirado() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1_000L);
        String token = jwtService.generarToken(usuario);

        assertFalse(jwtService.esTokenValido(token, usuario));
    }

    @Test
    void rechazaUnTokenDeOtroUsuario() {
        String token = jwtService.generarToken(usuario);
        UserDetails otro = new User(
                "vendedor@duoc.cl",
                "clave",
                List.of(new SimpleGrantedAuthority("ROLE_VENDEDOR")));

        assertFalse(jwtService.esTokenValido(token, otro));
    }
}
