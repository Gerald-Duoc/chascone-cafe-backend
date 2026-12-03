package com.chascone.cafe.dto;

import java.util.List;

import com.chascone.cafe.model.DetallePedido;
import com.chascone.cafe.model.Pedido;

public record PedidoResponse(
        Long id,
        String codigo,
        String fecha,
        String fechaISO,
        String cliente,
        String correoCliente,
        Float total,
        String estado,
        List<ItemPedidoResponse> items) {

    public record ItemPedidoResponse(
            Long id,
            String nombre,
            Float precio,
            Integer cantidad,
            Float subtotal) {

        public static ItemPedidoResponse from(DetallePedido detalle) {
            return new ItemPedidoResponse(
                    detalle.getProductoId(),
                    detalle.getNombreProducto(),
                    detalle.getPrecioUnitario(),
                    detalle.getCantidad(),
                    detalle.getSubtotal());
        }
    }

    public static PedidoResponse from(Pedido pedido) {
        List<ItemPedidoResponse> items = pedido.getItems().stream()
                .map(ItemPedidoResponse::from)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCodigo(),
                pedido.getFecha(),
                pedido.getFechaISO(),
                pedido.getCliente(),
                pedido.getCorreoCliente(),
                pedido.getTotal(),
                pedido.getEstado(),
                items);
    }
}
