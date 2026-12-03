package com.chascone.cafe.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * Pedido enviado desde el carrito. El servidor recalcula el total y valida el
 * stock; el navegador solo indica producto y cantidad.
 */
public record PedidoRequest(
        String cliente,
        String correoCliente,
        List<ItemPedidoRequest> items) {

    public record ItemPedidoRequest(
            @JsonAlias("id") Long productoId,
            Integer cantidad) {
    }
}
