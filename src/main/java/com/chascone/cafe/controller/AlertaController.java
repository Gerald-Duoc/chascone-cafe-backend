package com.chascone.cafe.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chascone.cafe.dto.AlertaRequest;
import com.chascone.cafe.dto.AlertaResponse;
import com.chascone.cafe.service.AlertaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping({"/api/v1/alertas", "/api/alertas"})
@Tag(name = "Alertas de stock", description = "Avisos cuando un producto llega a su nivel crítico")
@SecurityRequirement(name = "bearerAuth")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    @Operation(summary = "Listar alertas", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<List<AlertaResponse>> listar() {
        return ResponseEntity.ok(alertaService.listar());
    }

    @PostMapping
    @Operation(summary = "Generar alerta de stock", description = "Requiere rol ADMIN o VENDEDOR. Solo se registra si el stock es menor o igual al stock crítico.")
    public ResponseEntity<AlertaResponse> crear(
            @RequestBody AlertaRequest request,
            Authentication authentication) {
        String correo = authentication == null ? null : authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(alertaService.crear(request, correo));
    }

    @PatchMapping("/{id}/revisada")
    @Operation(summary = "Marcar alerta como revisada", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<AlertaResponse> marcarRevisada(@PathVariable Long id) {
        return ResponseEntity.ok(alertaService.marcarRevisada(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar alerta", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        alertaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
