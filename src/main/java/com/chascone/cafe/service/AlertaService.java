package com.chascone.cafe.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.AlertaRequest;
import com.chascone.cafe.dto.AlertaResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.AlertaStock;
import com.chascone.cafe.model.Producto;
import com.chascone.cafe.repository.AlertaStockRepository;
import com.chascone.cafe.repository.ProductoRepository;
import com.chascone.cafe.util.Fechas;
import com.chascone.cafe.util.Validaciones;

@Service
public class AlertaService {

    private final AlertaStockRepository alertaRepository;
    private final ProductoRepository productoRepository;

    public AlertaService(
            AlertaStockRepository alertaRepository,
            ProductoRepository productoRepository) {
        this.alertaRepository = alertaRepository;
        this.productoRepository = productoRepository;
    }

    public List<AlertaResponse> listar() {
        return alertaRepository.findAllByOrderByIdDesc().stream()
                .map(AlertaResponse::from)
                .toList();
    }

    public AlertaResponse crear(AlertaRequest request, String correoAutenticado) {
        if (request == null || request.productoId() == null) {
            throw new IllegalArgumentException("Debes indicar el producto para generar la alerta.");
        }

        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto no encontrado con id " + request.productoId()));

        int stock = producto.getStock() == null ? 0 : producto.getStock();
        int critico = producto.getStockCritico() == null ? 0 : producto.getStockCritico();

        if (stock > critico) {
            throw new IllegalArgumentException(
                    "El producto \"" + producto.getNombre() + "\" aún tiene stock suficiente (stock: "
                            + stock + ", crítico: " + critico + "). No se envió la alerta.");
        }

        String vendedor = !Validaciones.esBlanco(request.vendedor())
                ? request.vendedor().trim()
                : (correoAutenticado == null ? "Sistema" : correoAutenticado);

        AlertaStock alerta = new AlertaStock();
        alerta.setProductoId(producto.getId());
        alerta.setProducto(producto.getNombre());
        alerta.setStock(stock);
        alerta.setStockCritico(critico);
        alerta.setVendedor(vendedor);
        alerta.setEstado("pendiente");
        alerta.setFecha(Fechas.legible());
        alerta.setFechaISO(Fechas.iso());

        return AlertaResponse.from(alertaRepository.save(alerta));
    }

    public AlertaResponse marcarRevisada(Long id) {
        AlertaStock alerta = buscar(id);
        alerta.setEstado("revisada");
        return AlertaResponse.from(alertaRepository.save(alerta));
    }

    public void eliminar(Long id) {
        AlertaStock alerta = buscar(id);
        alertaRepository.delete(alerta);
    }

    private AlertaStock buscar(Long id) {
        return alertaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta no encontrada con id " + id));
    }
}
