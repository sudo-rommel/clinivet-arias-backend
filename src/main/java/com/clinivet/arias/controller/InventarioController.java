package com.clinivet.arias.controller;

import com.clinivet.arias.dto.*;
import com.clinivet.arias.service.IInventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario y Kardex", description = "Gestión de productos, lotes PEPS/FIFO, alertas y movimientos (Épica 5)")
public class InventarioController {

    private final IInventarioService inventarioService;

    public InventarioController(IInventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @PostMapping("/productos")
    @Operation(summary = "Registrar producto en catálogo (RF-27)")
    public ResponseEntity<ProductoInventarioResponse> registrarProducto(
            @Valid @RequestBody ProductoCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventarioService.registrarProducto(request));
    }

    @GetMapping("/productos")
    @Operation(summary = "Listar productos con stock actual (RF-28)")
    public ResponseEntity<List<ProductoInventarioResponse>> listarProductos() {
        return ResponseEntity.ok(inventarioService.listarProductos());
    }

    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada de inventario por lote (RF-29)")
    public ResponseEntity<MovimientoResponse> registrarEntrada(
            @Valid @RequestBody MovimientoEntradaRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventarioService.registrarEntrada(request, authentication.getName()));
    }

    @PostMapping("/salida")
    @Operation(summary = "Registrar salida de inventario con regla PEPS/FIFO (RF-30/31/32)")
    public ResponseEntity<List<MovimientoResponse>> registrarSalida(
            @Valid @RequestBody MovimientoSalidaRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventarioService.registrarSalida(request, authentication.getName()));
    }

    @GetMapping("/alertas")
    @Operation(summary = "Consultar alertas de stock mínimo y vencimiento próximo (RF-33/34)")
    public ResponseEntity<List<AlertaInventarioResponse>> obtenerAlertas() {
        return ResponseEntity.ok(inventarioService.obtenerAlertas());
    }

    @GetMapping("/movimientos")
    @Operation(summary = "Historial de movimientos de inventario (RF-35)")
    public ResponseEntity<List<MovimientoResponse>> listarMovimientos(
            @RequestParam(required = false) UUID medicamentoId) {
        return ResponseEntity.ok(inventarioService.listarMovimientos(medicamentoId));
    }
}
