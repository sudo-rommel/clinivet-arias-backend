package com.clinivet.arias.controller;

import com.clinivet.arias.service.IReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Exportación de reportes en formato Excel (.xlsx) con Apache POI (Épica 6)")
public class ReporteController {

    private static final MediaType EXCEL_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final IReporteService reporteService;

    public ReporteController(IReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/citas")
    @Operation(summary = "Descargar reporte Excel de citas (RF-36)")
    public ResponseEntity<byte[]> descargarReporteCitas() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_citas.xlsx")
                .contentType(EXCEL_MEDIA_TYPE)
                .body(reporteService.generarReporteCitasExcel());
    }

    @GetMapping("/historias")
    @Operation(summary = "Descargar reporte Excel de historias clínicas (RF-37)")
    public ResponseEntity<byte[]> descargarReporteHistorias(@RequestParam(required = false) UUID mascotaId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_historias.xlsx")
                .contentType(EXCEL_MEDIA_TYPE)
                .body(reporteService.generarReporteHistoriasExcel(mascotaId));
    }

    @GetMapping("/inventario")
    @Operation(summary = "Descargar reporte Excel de inventario actual (RF-38)")
    public ResponseEntity<byte[]> descargarReporteInventario() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_inventario.xlsx")
                .contentType(EXCEL_MEDIA_TYPE)
                .body(reporteService.generarReporteInventarioExcel());
    }

    @GetMapping("/alertas-inventario")
    @Operation(summary = "Descargar reporte Excel de alertas de inventario (RF-39)")
    public ResponseEntity<byte[]> descargarReporteAlertas() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_alertas_inventario.xlsx")
                .contentType(EXCEL_MEDIA_TYPE)
                .body(reporteService.generarReporteAlertasInventarioExcel());
    }
}
