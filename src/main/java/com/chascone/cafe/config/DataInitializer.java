package com.chascone.cafe.config;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chascone.cafe.model.Producto;
import com.chascone.cafe.model.Rol;
import com.chascone.cafe.model.Usuario;
import com.chascone.cafe.repository.ProductoRepository;
import com.chascone.cafe.repository.RolRepository;
import com.chascone.cafe.repository.UsuarioRepository;
import com.chascone.cafe.util.Fechas;

/**
 * Datos iniciales de la aplicación:
 * - Roles ROLE_ADMIN, ROLE_VENDEDOR y ROLE_CLIENTE.
 * - Usuarios de demostración (administrador, vendedor y cliente).
 * - Catálogo base de productos con sus códigos BEB/UTI/ACC.
 * Solo inserta si no existe, por lo que se puede ejecutar varias veces.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolAdmin = asegurarRol("ROLE_ADMIN");
        Rol rolVendedor = asegurarRol("ROLE_VENDEDOR");
        Rol rolCliente = asegurarRol("ROLE_CLIENTE");

        crearUsuarioSiNoExiste(rolAdmin, "admin@duoc.cl", "11.111.111-1", "Administrador",
                "Chascone", "Café", "1990-01-01", "Metropolitana de Santiago", "Santiago",
                "Av. Siempre Viva 742", "admin123");

        crearUsuarioSiNoExiste(rolVendedor, "vendedor@duoc.cl", "22.222.222-2", "Vendedor",
                "Chascone", "Café", "1992-05-15", "Metropolitana de Santiago", "Providencia",
                "Av. Providencia 1234", "vendedor123");

        crearUsuarioSiNoExiste(rolCliente, "cliente@duoc.cl", "33.333.333-3", "Cliente",
                "Demo", "Chascone", "2000-03-20", "Metropolitana de Santiago", "Ñuñoa",
                "Av. Irarrázaval 5678", "cliente123");

        if (productoRepository.count() == 0) {
            sembrarProductos();
        }
    }

    private Rol asegurarRol(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(new Rol(nombre)));
    }

    private void crearUsuarioSiNoExiste(
            Rol rol,
            String correo,
            String run,
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String fechaNacimiento,
            String region,
            String comuna,
            String direccion,
            String password) {

        if (usuarioRepository.existsByCorreo(correo)) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setRut(run);
        usuario.setNombre(nombre);
        usuario.setApellidoPaterno(apellidoPaterno);
        usuario.setApellidoMaterno(apellidoMaterno);
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setRegion(region);
        usuario.setComuna(comuna);
        usuario.setDireccion(direccion);
        usuario.setFechaRegistro(Fechas.legible());
        usuario.setRoles(new HashSet<>(Set.of(rol)));

        usuarioRepository.save(usuario);
    }

    private void sembrarProductos() {
        List<String[]> datos = List.of(
                new String[] { "BEB-001", "Espresso", "Bebidas",
                        "Café corto e intenso, base de todos los demás", "1500", "100", "10",
                        "fotos/Espresso.webp" },
                new String[] { "BEB-002", "Café Americano", "Bebidas",
                        "Espresso diluido en agua caliente, más suave y largo", "1800", "100", "10",
                        "fotos/Cafe americano.jpg" },
                new String[] { "BEB-003", "Café con Leche", "Bebidas",
                        "Espresso con leche caliente al vapor", "2200", "100", "10",
                        "fotos/Café con Leche.jpg" },
                new String[] { "BEB-004", "Cappuccino", "Bebidas",
                        "Espresso con leche vaporizada y espuma, espolvoreado con canela/cacao", "2500", "100",
                        "10", "fotos/Cappuccino.jpg" },
                new String[] { "BEB-005", "Cortado", "Bebidas",
                        "Espresso con una pequeña cantidad de leche tibia", "2000", "100", "10",
                        "fotos/Cortado.jpg" },
                new String[] { "UTI-001", "Prensa Francesa 500 ml", "Utensilios",
                        "Infusión de café de inmersión con émbolo, para 3 a 4 tazas", "9990", "15", "3",
                        "fotos/Prensa Francesa 500 ml.webp" },
                new String[] { "UTI-002", "Cafetera Moka 6 tazas", "Utensilios",
                        "Cafetera de acero inoxidable para café al estilo italiano", "14990", "15", "3",
                        "fotos/Cafetera Moka 6 tazas.webp" },
                new String[] { "UTI-003", "Cafetera de Goteo/Verter", "Utensilios",
                        "Set para preparar café por vertido manual (soporte + goteo)", "12990", "15", "3",
                        "fotos/Cafetera de Goteo.webp" },
                new String[] { "UTI-004", "Molinillo de Café Manual", "Utensilios",
                        "Molino de manivela con muelas de acero", "19990", "15", "3",
                        "fotos/Molinillo de Café Manual.jpg" },
                new String[] { "UTI-005", "Jarra de Leche (vaporera)", "Utensilios",
                        "Jarra de acero inoxidable 600 ml para espumar leche", "7990", "15", "3",
                        "fotos/Jarra de Leche (vaporera).jpg" },
                new String[] { "UTI-006", "Tetera de Cuello de Ganso", "Utensilios",
                        "Tetera con pico preciso para vertido controlado", "15990", "15", "3",
                        "fotos/Tetera de Cuello de Ganso.webp" },
                new String[] { "UTI-007", "Termómetro de Cocina", "Utensilios",
                        "Para controlar la temperatura del agua y la leche", "4990", "15", "3",
                        "fotos/Termómetro de Cocina.jpg" },
                new String[] { "UTI-008", "Balanza de Café", "Utensilios",
                        "Balanza de precisión con temporizador para dosificar", "13990", "15", "3",
                        "fotos/Balanza de Café.jpg" },
                new String[] { "UTI-009", "Filtros de Papel V60 (40 uds)", "Utensilios",
                        "Filtros cónicos para método de vertido", "3490", "15", "3",
                        "fotos/Filtros de Papel V60 (40 uds).jpg" },
                new String[] { "ACC-001", "Taza de Cerámica 250 ml", "Accesorios",
                        "Taza clásica para espresso y filtrado", "4990", "15", "3",
                        "fotos/Taza de Cerámica 250 ml.webp" });

        for (String[] dato : datos) {
            Producto producto = new Producto(
                    dato[0],
                    dato[1],
                    dato[2],
                    dato[3],
                    Float.valueOf(dato[4]),
                    Integer.valueOf(dato[5]),
                    Integer.valueOf(dato[6]),
                    dato[7],
                    dato[1]);
            productoRepository.save(producto);
        }
    }
}
