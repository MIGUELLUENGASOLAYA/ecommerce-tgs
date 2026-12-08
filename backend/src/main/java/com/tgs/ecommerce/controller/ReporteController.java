package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.ClienteFrecuenteResponse;
import com.tgs.ecommerce.dto.ProductoResponse;
import com.tgs.ecommerce.dto.ProductoVendidoResponse;
import com.tgs.ecommerce.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/productos-activos")
    public List<ProductoResponse> productosActivos() {
        return reporteService.productosActivos();
    }

    @GetMapping("/top-vendidos")          // ?limite=5 (por defecto 5)
    public List<ProductoVendidoResponse> topVendidos(@RequestParam(name = "limite", defaultValue = "5") int limite) {
        return reporteService.topMasVendidos(limite);
    }

    @GetMapping("/top-clientes")
    public List<ClienteFrecuenteResponse> topClientes(@RequestParam(name = "limite", defaultValue = "5") int limite) {
        return reporteService.topClientesFrecuentes(limite);
    }
}