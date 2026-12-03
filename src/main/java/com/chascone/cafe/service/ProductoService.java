package com.chascone.cafe.service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.ProductoRequest;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.Producto;
import com.chascone.cafe.repository.ProductoRepository;
import com.chascone.cafe.util.Validaciones;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAllByOrderByIdAsc();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id " + id));
    }

    public Producto crear(ProductoRequest request) {
        validar(request);

        String codigo = Validaciones.esBlanco(request.codigo())
                ? generarCodigo(request.categoria(), null)
                : request.codigo().trim().toUpperCase();

        if (productoRepository.existsByCodigo(codigo)) {
            throw new IllegalArgumentException("Ese código ya está en uso por otro producto.");
        }

        Producto producto = new Producto();
        aplicar(producto, request);
        producto.setCodigo(codigo);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, ProductoRequest request) {
        Producto producto = obtener(id);
        validar(request);

        String codigo = Validaciones.esBlanco(request.codigo())
                ? producto.getCodigo()
                : request.codigo().trim().toUpperCase();

        productoRepository.findByCodigo(codigo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException("Ese código ya está en uso por otro producto.");
                });

        aplicar(producto, request);
        producto.setCodigo(codigo);
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        Producto producto = obtener(id);
        productoRepository.delete(producto);
    }

    private void aplicar(Producto producto, ProductoRequest request) {
        producto.setNombre(request.nombre().trim());
        producto.setCategoria(Validaciones.esBlanco(request.categoria()) ? "Bebidas" : request.categoria());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setStockCritico(request.stockCritico() == null ? 3 : request.stockCritico());
        producto.setUrlImagen(request.urlImagen());
        producto.setAltImagen(request.altImagen());
    }

    private void validar(ProductoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos del producto son obligatorios.");
        }
        if (Validaciones.esBlanco(request.nombre())) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (request.precio() == null || request.precio() < 0) {
            throw new IllegalArgumentException("Ingresa un precio válido.");
        }
        if (request.stock() == null || request.stock() < 0) {
            throw new IllegalArgumentException("Ingresa un stock válido.");
        }
        if (request.stockCritico() != null && request.stockCritico() < 0) {
            throw new IllegalArgumentException("Ingresa un stock crítico válido.");
        }
        if (!Validaciones.esBlanco(request.codigo())
                && !request.codigo().trim().toUpperCase().matches("^[A-Z]{3}-\\d{3}$")) {
            throw new IllegalArgumentException("Usa el formato BEB-001 (3 letras, guion y 3 números).");
        }
    }

    private String generarCodigo(String categoria, Long exceptoId) {
        String prefijo = switch (categoria == null ? "" : categoria) {
            case "Utensilios" -> "UTI";
            case "Accesorios" -> "ACC";
            case "Bebidas" -> "BEB";
            default -> "PRO";
        };

        Set<String> usados = productoRepository.findAll().stream()
                .filter(producto -> exceptoId == null || !Objects.equals(producto.getId(), exceptoId))
                .map(Producto::getCodigo)
                .filter(Objects::nonNull)
                .map(codigo -> codigo.toUpperCase())
                .collect(Collectors.toSet());

        int numero = 1;
        while (usados.contains(prefijo + "-" + String.format("%03d", numero))) {
            numero++;
        }
        return prefijo + "-" + String.format("%03d", numero);
    }
}
