package com.clinivet.arias.service;

import com.clinivet.arias.dto.ProductoInventarioResponse;
import com.clinivet.arias.repository.CitaRepository;
import com.clinivet.arias.repository.ConsultaRepository;
import com.clinivet.arias.service.impl.ReporteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock private CitaRepository citaRepository;
    @Mock private ConsultaRepository consultaRepository;
    @Mock private IInventarioService inventarioService;

    @InjectMocks
    private ReporteServiceImpl reporteService;

    @Test
    void generarReporteCitasExcel_retornaBytesValidos() {
        when(citaRepository.findAll()).thenReturn(List.of());
        byte[] bytes = reporteService.generarReporteCitasExcel();
        assertTrue(bytes.length > 0);
    }

    @Test
    void generarReporteInventarioExcel_retornaBytesValidos() {
        when(inventarioService.listarProductos()).thenReturn(List.of(
                new ProductoInventarioResponse(UUID.randomUUID(), "Amoxicilina", "Amoxicilina",
                        "500mg", "tableta", BigDecimal.valueOf(5), BigDecimal.TEN, false, true)));
        byte[] bytes = reporteService.generarReporteInventarioExcel();
        assertTrue(bytes.length > 0);
    }
}
