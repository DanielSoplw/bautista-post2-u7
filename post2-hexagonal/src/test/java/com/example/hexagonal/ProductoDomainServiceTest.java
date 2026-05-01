package com.example.hexagonal;

import com.example.hexagonal.domain.model.Producto;
import com.example.hexagonal.domain.model.PrecioInvalidoException;
import com.example.hexagonal.domain.model.StockInsuficienteException;
import com.example.hexagonal.domain.port.out.ProductoRepositoryPort;
import com.example.hexagonal.domain.service.ProductoDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba unitaria del dominio puro — sin @SpringBootTest ni contexto Spring.
 * Demuestra que ProductoDomainService es testeable de forma aislada.
 */
class ProductoDomainServiceTest {

    private ProductoDomainService service;

    @BeforeEach
    void setUp() {
        // Implementación en memoria del puerto de salida para pruebas
        ProductoRepositoryPort inMemoryRepo = new ProductoRepositoryPort() {
            private final java.util.Map<Long, Producto> store = new java.util.HashMap<>();
            private long nextId = 1L;

            @Override
            public Producto guardar(Producto producto) {
                if (producto.getId() == null) {
                    producto.setId(nextId++);
                }
                store.put(producto.getId(), producto);
                return producto;
            }

            @Override
            public Optional<Producto> buscarPorId(Long id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public List<Producto> buscarTodos() {
                return List.copyOf(store.values());
            }

            @Override
            public void eliminar(Long id) {
                store.remove(id);
            }
        };

        service = new ProductoDomainService(inMemoryRepo);
    }

    @Test
    void crearProducto_precioValido_debeGuardar() {
        Producto p = new Producto(null, "Laptop", "Portátil", new BigDecimal("2500000"), 10);
        Producto creado = service.crear(p);
        assertNotNull(creado.getId());
        assertEquals("Laptop", creado.getNombre());
    }

    @Test
    void crearProducto_precioCero_debeLanzarExcepcion() {
        Producto p = new Producto(null, "X", "Y", BigDecimal.ZERO, 5);
        assertThrows(PrecioInvalidoException.class, () -> service.crear(p));
    }

    @Test
    void reducirStock_cantidadValida_debeDescontar() {
        Producto p = service.crear(
                new Producto(null, "Mouse", "Inalámbrico", new BigDecimal("50000"), 20));
        Producto resultado = service.reducirStock(p.getId(), 5);
        assertEquals(15, resultado.getStock());
    }

    @Test
    void reducirStock_cantidadExcesiva_debeLanzarExcepcion() {
        Producto p = service.crear(
                new Producto(null, "Teclado", "Mecánico", new BigDecimal("150000"), 3));
        assertThrows(StockInsuficienteException.class,
                () -> service.reducirStock(p.getId(), 10));
    }
}
