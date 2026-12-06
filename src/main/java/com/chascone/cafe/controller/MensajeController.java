package com.chascone.cafe.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chascone.cafe.dto.EstadoRequest;
import com.chascone.cafe.dto.MensajeRequest;
import com.chascone.cafe.dto.MensajeResponse;
import com.chascone.cafe.service.MensajeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping({"/api/v1/mensajes", "/api/mensajes"})
@Tag(name = "Mensajes", description = "Formulario de contacto y bandeja de entrada")
public class MensajeController {

    private final MensajeService mensajeService;

    public MensajeController(MensajeService mensajeService) {
        this.mensajeService = mensajeService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mensajes", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<List<MensajeResponse>> listar() {
        return ResponseEntity.ok(mensajeService.listar());
    }

    @PostMapping
    @Operation(summary = "Enviar mensaje de contacto", description = "Endpoint público. Valida nombre, correo permitido y largo del mensaje.")
    public ResponseEntity<MensajeResponse> crear(@RequestBody MensajeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mensajeService.crear(request));
    }

    @PatchMapping("/{id}/estado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar estado del mensaje", description = "Requiere rol ADMIN o VENDEDOR. Estados válidos: Nuevo y Leído.")
    public ResponseEntity<MensajeResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody EstadoRequest request) {
        return ResponseEntity.ok(mensajeService.cambiarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar mensaje", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mensajeService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
