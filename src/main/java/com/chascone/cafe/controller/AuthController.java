package com.chascone.cafe.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chascone.cafe.dto.AuthResponse;
import com.chascone.cafe.dto.LoginRequest;
import com.chascone.cafe.dto.RegisterRequest;
import com.chascone.cafe.dto.UsuarioResponse;
import com.chascone.cafe.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping({"/api/v1/auth", "/api/auth"})
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y sesión actual con JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo cliente", description = "Crea un usuario con rol ROLE_CLIENTE y devuelve su JWT. Endpoint público.")
    public ResponseEntity<AuthResponse> registrar(@RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida correo y contraseña, y devuelve un token JWT con los roles del usuario. Endpoint público.")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Renovar token JWT",
            description = "Recibe un JWT vigente en el header Authorization y devuelve un token nuevo con la misma identidad y roles. Permite mantener la sesión activa sin volver a pedir la contraseña.")
    public ResponseEntity<AuthResponse> renovar(Authentication authentication) {
        return ResponseEntity.ok(authService.renovarToken(authentication.getName()));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener usuario autenticado", description = "Devuelve los datos del usuario dueño del token JWT enviado en el header Authorization.")
    public ResponseEntity<UsuarioResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.usuarioActual(authentication.getName()));
    }
}
