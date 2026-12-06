package com.chascone.cafe.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chascone.cafe.dto.PedidoRequest;
import com.chascone.cafe.dto.PedidoResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.AlertaStock;
import com.chascone.cafe.model.Pedido;
import com.chascone.cafe.model.Producto;
import com.chascone.cafe.repository.AlertaStockRepository;
import com.chascone.cafe.repository.PedidoRepository;
import com.chascone.cafe.repository.ProductoRepository;

/**
 * Pruebas de la logica de negocio de pedidos: calculo de total, descuento de
 * stock y generacion automatica de alertas cuando el stock queda critico.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private AlertaStockRepository alertaRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Producto producto(int stock, int stockCritico) {
        Producto producto = new Producto(
                "BEB-001", "Espresso", "Bebidas", "Cafe espresso",
                1000f, stock, stockCritico, "fotos/Espresso.webp", "Espresso");
        producto.setId(1L);
        return producto;
    }

    @Test
    void creaElPedidoCalculaElTotalYDescuentaStock() {
        Producto espresso = producto(5, 1);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(espresso));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        PedidoRequest request = new PedidoRequest(
                "Ana Perez",
                "ana@duoc.cl",
                List.of(new PedidoRequest.ItemPedidoRequest(1L, 2)));

        PedidoResponse respuesta = pedidoService.crear(request);

        assertEquals(2000f, respuesta.total());
        assertEquals(1, respuesta.items().size());
        assertEquals(2, respuesta.items().get(0).cantidad());
        assertEquals(3, espresso.getStock());
        verify(productoRepository).save(espresso);
        verify(alertaRepository, never()).save(any(AlertaStock.class));
    }

    @Test
    void rechazaUnPedidoSinProductos() {
        PedidoRequest request = new PedidoRequest("Ana", "ana@duoc.cl", List.of());

        assertThrows(IllegalArgumentException.class, () -> pedidoService.crear(request));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void rechazaCantidadesMayoresAlStockDisponible() {
        Producto espresso = producto(1, 0);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(espresso));

        PedidoRequest request = new PedidoRequest(
                "Ana",
                "ana@duoc.cl",
                List.of(new PedidoRequest.ItemPedidoRequest(1L, 5)));

        assertThrows(IllegalArgumentException.class, () -> pedidoService.crear(request));
        assertEquals(1, espresso.getStock());
        verify(productoRepository, never()).save(any(Producto.class));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void generaAlertaCuandoElStockQuedaCritico() {
        Producto espresso = producto(1, 1);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(espresso));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        when(alertaRepository.existsByProductoIdAndEstado(1L, "pendiente")).thenReturn(false);

        PedidoRequest request = new PedidoRequest(
                "Ana",
                "ana@duoc.cl",
                List.of(new PedidoRequest.ItemPedidoRequest(1L, 1)));

        pedidoService.crear(request);

        ArgumentCaptor<AlertaStock> captor = ArgumentCaptor.forClass(AlertaStock.class);
        verify(alertaRepository).save(captor.capture());
        AlertaStock alerta = captor.getValue();
        assertEquals(1L, alerta.getProductoId());
        assertEquals(0, alerta.getStock());
        assertEquals("pendiente", alerta.getEstado());
        assertEquals("Sistema", alerta.getVendedor());
    }

    @Test
    void informaCuandoElProductoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        PedidoRequest request = new PedidoRequest(
                "Ana",
                "ana@duoc.cl",
                List.of(new PedidoRequest.ItemPedidoRequest(99L, 1)));

        assertThrows(RecursoNoEncontradoException.class, () -> pedidoService.crear(request));
    }
}
