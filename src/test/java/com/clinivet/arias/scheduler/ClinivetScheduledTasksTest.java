package com.clinivet.arias.scheduler;

import com.clinivet.arias.model.Medicamento;
import com.clinivet.arias.repository.CitaRepository;
import com.clinivet.arias.repository.MedicamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinivetScheduledTasksTest {

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @Mock
    private CitaRepository citaRepository;

    @InjectMocks
    private ClinivetScheduledTasks scheduledTasks;

    @Test
    @DisplayName("Cron verificarStockMinimoDiario consulta medicamentos activos")
    void verificarStockMinimoDiario_consultaActivos() {
        Medicamento med = new Medicamento();
        med.setNombre("Amoxicilina");
        med.setStockMinimo(BigDecimal.valueOf(5));

        when(medicamentoRepository.findByActivoTrue()).thenReturn(List.of(med));

        scheduledTasks.verificarStockMinimoDiario();

        verify(medicamentoRepository).findByActivoTrue();
    }

    @Test
    @DisplayName("Cron resumenOperativoNocturno consulta conteos de citas y medicamentos")
    void resumenOperativoNocturno_consultaConteos() {
        when(citaRepository.count()).thenReturn(15L);
        when(medicamentoRepository.count()).thenReturn(8L);

        scheduledTasks.resumenOperativoNocturno();

        verify(citaRepository).count();
        verify(medicamentoRepository).count();
    }
}
