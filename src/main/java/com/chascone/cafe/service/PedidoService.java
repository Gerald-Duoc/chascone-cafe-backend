package com.chascone.cafe.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chascone.cafe.dto.PedidoRequest;
import com.chascone.cafe.dto.PedidoResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.AlertaStock;
import com.chascone.cafe.model.DetallePedido;
import com.chascone.cafe.model.Pedido;
import com.chascone.cafe.model.Producto;
import com.chascone.cafe.repository.AlertaStockRepository;
import com.chascone.cafe.repository.PedidoRepository;
import com.chascone.cafe.repository.ProductoRepository;
import com.chascone.cafe.util.Fechas;
import com.chascone.cafe.util.Validaciones;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final AlertaStockRepository alertaRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            AlertaStockRepository alertaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.alertaRepository = alertaRepository;
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("El pedido no tiene productos.");
        }

        Pedido pedido = new Pedido();
        pedido.setCodigo("PED-" + System.currentTimeMillis());
        pedido.setFecha(Fechas.legible());
        pedido.setFechaISO(Fechas.iso());
        pedido.setCliente(Validaciones.esBlanco(request.cliente()) ? "Invitado" : request.cliente().trim());
        pedido.setCorreoCliente(request.correoCliente() == null ? "" : request.correoCliente().trim().toLowerCase());
        pedido.setEstado("Registrado");

        float total = 0;
        List<Producto> afectados = new ArrayList<>();

        for (PedidoRequest.ItemPedidoRequest item : request.items()) {
            if (item == null || item.productoId() == null) {
                throw new IllegalArgumentException("Cada item del pedido debe indicar un producto.");
            }

            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Producto no encontrado con id " + item.productoId()));

            int cantidad = item.cantidad() == null ? 0 : item.cantidad();
            int stock = producto.getStock() == null ? 0 : producto.getStock();

            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad de " + producto.getNombre() + " debe ser mayor que cero.");
            }
            if (cantidad > stock) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente de " + producto.getNombre()
                                + ". Disponible: " + stock + ".");
            }

            float subtotal = producto.getPrecio() * cantidad;

            DetallePedido detalle = new DetallePedido();
            detalle.setProductoId(producto.getId());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(subtotal);
            pedido.agregarItem(detalle);

            producto.setStock(stock - cantidad);
            productoRepository.save(producto);

            total += subtotal;
            afectados.add(producto);
        }

        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);

        // Si un producto quedo en nivel critico, se registra una alerta automatica.
        for (Producto producto : afectados) {
            int stock = producto.getStock() == null ? 0 : producto.getStock();
            int critico = producto.getStockCritico() == null ? 0 : producto.getStockCritico();
            if (stock <= critico
                    && !alertaRepository.existsByProductoIdAndEstado(producto.getId(), "pendiente")) {
                AlertaStock alerta = new AlertaStock();
                alerta.setProductoId(producto.getId());
                alerta.setProducto(producto.getNombre());
                alerta.setStock(stock);
                alerta.setStockCritico(critico);
                alerta.setVendedor("Sistema");
                alerta.setEstado("pendiente");
                alerta.setFecha(Fechas.legible());
                alerta.setFechaISO(Fechas.iso());
                alertaRepository.save(alerta);
            }
        }

        return PedidoResponse.from(guardado);
    }

    public List<PedidoResponse> listar() {
        return pedidoRepository.findAllByOrderByIdDesc().stream()
                .map(PedidoResponse::from)
                .toList();
    }

    public List<PedidoResponse> listarMios(String correo) {
        return pedidoRepository.findByCorreoClienteIgnoreCaseOrderByIdDesc(correo).stream()
                .map(PedidoResponse::from)
                .toList();
    }

    public PedidoResponse obtener(Long id) {
        return PedidoResponse.from(buscar(id));
    }

    public PedidoResponse actualizarEstado(Long id, String estado) {
        if (Validaciones.esBlanco(estado)) {
            throw new IllegalArgumentException("Debes indicar el nuevo estado del pedido.");
        }
        Pedido pedido = buscar(id);
        pedido.setEstado(estado.trim());
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        pedidoRepository.delete(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado con id " + id));
    }
}
