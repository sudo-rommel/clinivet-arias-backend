package com.clinivet.arias.service.impl;

import com.clinivet.arias.dto.AlertaInventarioResponse;
import com.clinivet.arias.dto.ProductoInventarioResponse;
import com.clinivet.arias.model.Cita;
import com.clinivet.arias.model.Consulta;
import com.clinivet.arias.repository.CitaRepository;
import com.clinivet.arias.repository.ConsultaRepository;
import com.clinivet.arias.service.IInventarioService;
import com.clinivet.arias.service.IReporteService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Servicio de generación de reportes en formato Excel (.xlsx) usando Apache POI (Épica 6: RF-36 a RF-39).
 */
@Service
public class ReporteServiceImpl implements IReporteService {

    private static final Logger log = LoggerFactory.getLogger(ReporteServiceImpl.class);

    private final CitaRepository citaRepository;
    private final ConsultaRepository consultaRepository;
    private final IInventarioService inventarioService;

    public ReporteServiceImpl(CitaRepository citaRepository,
                              ConsultaRepository consultaRepository,
                              IInventarioService inventarioService) {
        this.citaRepository = citaRepository;
        this.consultaRepository = consultaRepository;
        this.inventarioService = inventarioService;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generarReporteCitasExcel() {
        List<Cita> citas = citaRepository.findAll();
        String[] headers = {"ID", "Fecha/Hora", "Estado", "Motivo", "Mascota ID", "Veterinario"};
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Citas");
            crearCabecera(wb, sheet, headers);
            int rowIdx = 1;
            for (Cita c : citas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(c.getId().toString());
                row.createCell(1).setCellValue(c.getFechaHora() != null ? c.getFechaHora().toString() : "");
                row.createCell(2).setCellValue(c.getEstado() != null ? c.getEstado().name() : "");
                row.createCell(3).setCellValue(c.getMotivo() != null ? c.getMotivo() : "");
                row.createCell(4).setCellValue(c.getMascotaId() != null ? c.getMascotaId().toString() : "");
                row.createCell(5).setCellValue(c.getVeterinario() != null && c.getVeterinario().getUsuario() != null
                        ? c.getVeterinario().getUsuario().getNombre() : "");
            }
            wb.write(out);
            log.info("Reporte Excel de citas generado con {} registros (RF-36)", citas.size());
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Error al generar reporte Excel de citas", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generarReporteHistoriasExcel(UUID mascotaId) {
        List<Consulta> consultas = consultaRepository.findAll();
        String[] headers = {"ID", "Fecha", "Cita ID", "Peso (kg)", "Temperatura (C)", "Motivo", "Diagnóstico"};
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Historias Clinicas");
            crearCabecera(wb, sheet, headers);
            int rowIdx = 1;
            for (Consulta c : consultas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(c.getId().toString());
                row.createCell(1).setCellValue(c.getCreatedAt() != null ? c.getCreatedAt().toString() : "");
                row.createCell(2).setCellValue(c.getCitaId() != null ? c.getCitaId().toString() : "");
                row.createCell(3).setCellValue(c.getPesoKg() != null ? c.getPesoKg().doubleValue() : 0.0);
                row.createCell(4).setCellValue(c.getTemperaturaC() != null ? c.getTemperaturaC().doubleValue() : 0.0);
                row.createCell(5).setCellValue(c.getMotivo() != null ? c.getMotivo() : "");
                row.createCell(6).setCellValue(c.getDiagnostico() != null ? c.getDiagnostico() : "");
            }
            wb.write(out);
            log.info("Reporte Excel de historias clínicas generado con {} registros (RF-37)", consultas.size());
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Error al generar reporte Excel de historias clínicas", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generarReporteInventarioExcel() {
        List<ProductoInventarioResponse> productos = inventarioService.listarProductos();
        String[] headers = {"ID", "Nombre", "Principio Activo", "Unidad", "Stock Actual", "Stock Mínimo", "Bajo Stock"};
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Inventario Actual");
            crearCabecera(wb, sheet, headers);
            int rowIdx = 1;
            for (ProductoInventarioResponse p : productos) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.id().toString());
                row.createCell(1).setCellValue(p.nombre());
                row.createCell(2).setCellValue(p.principioActivo() != null ? p.principioActivo() : "");
                row.createCell(3).setCellValue(p.unidadMedida());
                row.createCell(4).setCellValue(p.stockTotal().doubleValue());
                row.createCell(5).setCellValue(p.stockMinimo().doubleValue());
                row.createCell(6).setCellValue(Boolean.TRUE.equals(p.bajoStock()) ? "SI" : "NO");
            }
            wb.write(out);
            log.info("Reporte Excel de inventario generado con {} productos (RF-38)", productos.size());
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Error al generar reporte Excel de inventario", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generarReporteAlertasInventarioExcel() {
        List<AlertaInventarioResponse> alertas = inventarioService.obtenerAlertas();
        String[] headers = {"Tipo Alerta", "Medicamento", "Lote", "Cantidad Actual", "Stock Mínimo", "Fecha Vencimiento"};
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Alertas Inventario");
            crearCabecera(wb, sheet, headers);
            int rowIdx = 1;
            for (AlertaInventarioResponse a : alertas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(a.tipoAlerta());
                row.createCell(1).setCellValue(a.medicamentoNombre());
                row.createCell(2).setCellValue(a.numeroLote());
                row.createCell(3).setCellValue(a.cantidadActual().doubleValue());
                row.createCell(4).setCellValue(a.stockMinimo().doubleValue());
                row.createCell(5).setCellValue(a.fechaVencimiento() != null ? a.fechaVencimiento().toString() : "-");
            }
            wb.write(out);
            log.info("Reporte Excel de alertas generado con {} registros (RF-39)", alertas.size());
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Error al generar reporte Excel de alertas", e);
        }
    }

    private void crearCabecera(Workbook wb, Sheet sheet, String[] headers) {
        Row headerRow = sheet.createRow(0);
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }
}
