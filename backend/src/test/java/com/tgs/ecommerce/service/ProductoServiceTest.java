package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.ProductoRequest;
import com.tgs.ecommerce.dto.ProductoResponse;
import com.tgs.ecommerce.entity.Inventario;
import com.tgs.ecommerce.entity.Producto;
import com.tgs.ecommerce.exception.RecursoNoEncontradoException;
import com.tgs.ecommerce.repository.InventarioRepository;
import com.tgs.ecommerce.repository.ProductoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)   // activa Mockito en esta clase de prueba
class ProductoServiceTest {

    @Mock                              // repositorio FALSO (no toca la base de datos)
    private ProductoRepository productoRepository;

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks                       // el servicio REAL, con los mocks inyectados
    private ProductoService productoService;

    @Test
    @DisplayName("Crear producto guarda el producto y su inventario")
    void crear_guardaProductoEInventario() {
        // Arrange
        ProductoRequest req = new ProductoRequest("Mouse", "Mouse 2.4 GHz", "Tecnología",
                new BigDecimal("45000"), 20);
        when(inventarioRepository.findByProductoId(any()))
                .thenReturn(Optional.of(Inventario.builder().cantidad(20).build()));

        // Act
        ProductoResponse res = productoService.crear(req);

        // Assert
        verify(productoRepository, times(1)).save(any(Producto.class));   // se guardó el producto

        ArgumentCaptor<Inventario> captor = ArgumentCaptor.forClass(Inventario.class);
        verify(inventarioRepository).save(captor.capture());              // atrapa el inventario guardado
        assertThat(captor.getValue().getCantidad()).isEqualTo(20);

        assertThat(res.nombre()).isEqualTo("Mouse");
        assertThat(res.activo()).isTrue();
        assertThat(res.stock()).isEqualTo(20);
    }

    @Test
    @DisplayName("Obtener un producto que no existe lanza RecursoNoEncontradoException")
    void obtener_idInexistente_lanzaExcepcion() {
        // Arrange
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> productoService.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Eliminar hace borrado lógico: el producto queda inactivo")
    void eliminar_marcaProductoInactivo() {
        // Arrange
        Producto producto = Producto.builder().id(1L).nombre("Mouse").activo(true).build();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // Act
        productoService.eliminar(1L);

        // Assert
        assertThat(producto.getActivo()).isFalse();                 // quedó inactivo
        verify(productoRepository, never()).delete(any(Producto.class));    // NUNCA se borró de verdad
    }
}