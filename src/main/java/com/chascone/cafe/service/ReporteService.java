package com.chascone.cafe.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.ReporteResponse;
import com.chascone.cafe.model.DetallePedido;
import com.chascone.cafe.model.Pedido;
import com.chascone.cafe.repository.PedidoRepository;

@Service
public class ReporteService {

    private final PedidoRepository pedidoRepository;

    public ReporteService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public ReporteResponse calcular(String periodo) {
        List<Pedido> pedidos = filtrarPorPeriodo(pedidoRepository.findAll(), periodo);

        float total = 0;
        int unidades = 0;

        Map<Long, float[]> acumulado = new LinkedHashMap<>();
        Map<Long, String> nombres = new LinkedHashMap<>();

        for (Pedido pedido : pedidos) {
            total += pedido.getTotal() == null ? 0 : pedido.getTotal();
            for (DetallePedido item : pedido.getItems()) {
                Long clave = item.getProductoId();
                float[] valores = acumulado.computeIfAbsent(clave, k -> new float[2]);
                int cantidad = item.getCantidad() == null ? 0 : item.getCantidad();
                float subtotal = item.getSubtotal() == null ? 0 : item.getSubtotal();

                valores[0] += cantidad;
                valores[1] += subtotal;
                unidades += cantidad;
                nombres.putIfAbsent(clave, item.getNombreProducto());
            }
        }

        List<ReporteResponse.FilaReporte> filas = new ArrayList<>();
        for (Map.Entry<Long, float[]> entrada : acumulado.entrySet()) {
            float[] valores = entrada.getValue();
            filas.add(new ReporteResponse.FilaReporte(
                    entrada.getKey(),
                    nombres.get(entrada.getKey()),
                    (int) valores[0],
                    valores[1]));
        }
        filas.sort(Comparator.comparing(ReporteResponse.FilaReporte::ingreso).reversed());

        float ticket = pedidos.isEmpty() ? 0 : total / pedidos.size();

        return new ReporteResponse(pedidos.size(), total, unidades, ticket, filas);
    }

    private List<Pedido> filtrarPorPeriodo(List<Pedido> pedidos, String periodo) {
        if (periodo == null || periodo.isBlank() || periodo.equalsIgnoreCase("todo")) {
            return pedidos;
        }

        LocalDate desde = LocalDate.now();
        if (periodo.equals("7")) {
            desde = desde.minusDays(6);
        } else if (periodo.equals("30")) {
            desde = desde.minusDays(29);
        } else {
            return pedidos;
        }

        List<Pedido> filtrados = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            OffsetDateTime fecha = leerFecha(pedido.getFechaISO());
            if (fecha != null && !fecha.toLocalDate().isBefore(desde)) {
                filtrados.add(pedido);
            }
        }
        return filtrados;
    }

    private OffsetDateTime leerFecha(String fechaISO) {
        if (fechaISO == null || fechaISO.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(fechaISO);
        } catch (RuntimeException e) {
            try {
                return LocalDate.parse(fechaISO).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
            } catch (RuntimeException ignored) {
                return null;
            }
        }
    }
}
