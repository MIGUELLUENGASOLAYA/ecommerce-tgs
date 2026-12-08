package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.ClienteFrecuenteResponse;
import com.tgs.ecommerce.dto.ProductoResponse;
import com.tgs.ecommerce.dto.ProductoVendidoResponse;
import com.tgs.ecommerce.repository.DetalleOrdenRepository;
import com.tgs.ecommerce.repository.OrdenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ProductoService productoService;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final OrdenRepository ordenRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> productosActivos() {
        return productoService.listarActivos();
    }

    @Transactional(readOnly = true)
    public List<ProductoVendidoResponse> topMasVendidos(int limite) {
        return detalleOrdenRepository.topMasVendidos(PageRequest.of(0, limite));   // página 0, N resultados
    }

    @Transactional(readOnly = true)
    public List<ClienteFrecuenteResponse> topClientesFrecuentes(int limite) {
        return ordenRepository.topClientesFrecuentes(PageRequest.of(0, limite));
    }
}