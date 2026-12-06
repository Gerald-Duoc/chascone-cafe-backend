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

import com.chascone.cafe.dto.EstadoRequest;
import com.chascone.cafe.dto.PedidoRequest;
import com.chascone.cafe.dto.PedidoResponse;
import com.chascone.cafe.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping({"/api/v1/pedidos", "/api/pedidos"})
@Tag(name = "Pedidos", description = "Registro de pedidos y control de stock")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar pedidos", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<List<PedidoResponse>> listar() {
        return ResponseEntity.ok(pedidoService.listar());
    }

    @GetMapping("/mis-pedidos")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mis pedidos", description = "Devuelve los pedidos del correo autenticado. Requiere iniciar sesión.")
    public ResponseEntity<List<PedidoResponse>> misPedidos(Authentication authentication) {
        return ResponseEntity.ok(pedidoService.listarMios(authentication.getName()));
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Obtener pedido por id", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<PedidoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Crear pedido", description = "Endpoint público. El servidor valida stock, descuenta unidades y calcula el total. Si el stock queda crítico genera una alerta.")
    public ResponseEntity<PedidoResponse> crear(@RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(request));
    }

    @PatchMapping("/{id}/estado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar estado de un pedido", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<PedidoResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody EstadoRequest request) {
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar pedido", description = "Requiere rol ADMIN o VENDEDOR.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
