package com.chascone.cafe.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chascone.cafe.dto.ReporteResponse;
import com.chascone.cafe.service.ReporteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping({"/api/v1/reportes", "/api/reportes"})
@Tag(name = "Reportes", description = "Resumen de ventas por periodo (solo administradores)")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/ventas")
    @Operation(summary = "Reporte de ventas", description = "Requiere rol ADMIN. El parámetro periodo acepta: todo, 7 o 30 días.")
    public ResponseEntity<ReporteResponse> ventas(
            @RequestParam(defaultValue = "todo") String periodo) {
        return ResponseEntity.ok(reporteService.calcular(periodo));
    }
}
