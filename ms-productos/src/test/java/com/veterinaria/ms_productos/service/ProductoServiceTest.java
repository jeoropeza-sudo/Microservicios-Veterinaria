package com.veterinaria.ms_productos.service;

import com.veterinaria.ms_productos.model.Producto;
import com.veterinaria.ms_productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void devuelveVacioCuandoNoHayStockSuficiente() {
        when(productoRepository.descontarStockDisponible("P1", 5)).thenReturn(0);

        assertTrue(productoService.descontarStock("P1", 5).isEmpty());
    }

    @Test
    void devuelveProductoActualizadoCuandoDescuentaStock() {
        Producto producto = new Producto(
                "P1", "Producto", "Categoria", null, null, null, 2, 100, "imagen.png", null
        );
        when(productoRepository.descontarStockDisponible("P1", 3)).thenReturn(1);
        when(productoRepository.findById("P1")).thenReturn(Optional.of(producto));

        assertSame(producto, productoService.descontarStock("P1", 3).orElseThrow());
    }
}
