package com.clinivet.arias.service;

import com.clinivet.arias.dto.*;
import com.clinivet.arias.model.*;
import com.clinivet.arias.repository.*;
import com.clinivet.arias.service.impl.InventarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock private MedicamentoRepository medicamentoRepository;
    @Mock private LoteMedicamentoRepository loteRepository;
    @Mock private MovimientoInventarioRepository movimientoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ConsultaRepository consultaRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    @Test
    void registrarProducto_exitoso() {
        Medicamento med = new Medicamento();
        med.setId(UUID.randomUUID());
        med.setNombre("Ivermectina");
        med.setUnidadMedida("ml");
        med.setStockMinimo(BigDecimal.valueOf(5));
        med.setActivo(true);

        when(medicamentoRepository.save(any(Medicamento.class))).thenReturn(med);

        ProductoInventarioResponse res = inventarioService.registrarProducto(
                new ProductoCreateRequest("Ivermectina", "Ivermectina", "1%", "ml", BigDecimal.valueOf(5)));

        assertNotNull(res);
        assertEquals("Ivermectina", res.nombre());
        assertEquals(BigDecimal.ZERO, res.stockTotal());
    }

    @Test
    void registrarSalida_pepsFifo_descuentaLoteMasProximoAVencer() {
        UUID medId = UUID.randomUUID();
        Medicamento med = new Medicamento();
        med.setId(medId);
        med.setNombre("Amoxicilina");

        Usuario usuario = new Usuario();
        usuario.setEmail("admin@clinivet.com");

        LoteMedicamento lote1 = new LoteMedicamento();
        lote1.setId(UUID.randomUUID());
        lote1.setMedicamento(med);
        lote1.setNumeroLote("LOT-1");
        lote1.setFechaVencimiento(LocalDate.now().plusDays(10));
        lote1.setCantidadActual(BigDecimal.valueOf(4));

        LoteMedicamento lote2 = new LoteMedicamento();
        lote2.setId(UUID.randomUUID());
        lote2.setMedicamento(med);
        lote2.setNumeroLote("LOT-2");
        lote2.setFechaVencimiento(LocalDate.now().plusDays(60));
        lote2.setCantidadActual(BigDecimal.valueOf(10));

        when(medicamentoRepository.findById(medId)).thenReturn(Optional.of(med));
        when(usuarioRepository.findByEmail("admin@clinivet.com")).thenReturn(Optional.of(usuario));
        when(loteRepository.findByMedicamentoIdAndCantidadActualGreaterThanOrderByFechaVencimientoAsc(
                medId, BigDecimal.ZERO)).thenReturn(List.of(lote1, lote2));
        when(loteRepository.save(any(LoteMedicamento.class))).thenAnswer(i -> i.getArgument(0));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenAnswer(i -> i.getArgument(0));

        List<MovimientoResponse> res = inventarioService.registrarSalida(
                new MovimientoSalidaRequest(medId, BigDecimal.valueOf(6), "Dispensación", null),
                "admin@clinivet.com");

        assertEquals(2, res.size());
        assertEquals(BigDecimal.ZERO, lote1.getCantidadActual());
        assertEquals(BigDecimal.valueOf(8), lote2.getCantidadActual());
    }

    @Test
    void registrarSalida_stockInsuficiente_lanzaExcepcion() {
        UUID medId = UUID.randomUUID();
        Medicamento med = new Medicamento();
        med.setId(medId);
        med.setNombre("Amoxicilina");

        Usuario usuario = new Usuario();
        usuario.setEmail("admin@clinivet.com");

        when(medicamentoRepository.findById(medId)).thenReturn(Optional.of(med));
        when(usuarioRepository.findByEmail("admin@clinivet.com")).thenReturn(Optional.of(usuario));
        when(loteRepository.findByMedicamentoIdAndCantidadActualGreaterThanOrderByFechaVencimientoAsc(
                medId, BigDecimal.ZERO)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                inventarioService.registrarSalida(
                        new MovimientoSalidaRequest(medId, BigDecimal.valueOf(5), "Venta", null),
                        "admin@clinivet.com"));
    }
}
