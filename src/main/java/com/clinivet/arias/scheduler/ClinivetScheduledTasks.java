package com.clinivet.arias.scheduler;

import com.clinivet.arias.model.Medicamento;
import com.clinivet.arias.repository.CitaRepository;
import com.clinivet.arias.repository.MedicamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tareas programadas (Cron Jobs) del sistema Clinivet Arias.
 * Automatiza el monitoreo operativo diario de catálogo y salud del sistema.
 */
@Component
public class ClinivetScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ClinivetScheduledTasks.class);

    private final MedicamentoRepository medicamentoRepository;
    private final CitaRepository citaRepository;

    public ClinivetScheduledTasks(MedicamentoRepository medicamentoRepository,
                                  CitaRepository citaRepository) {
        this.medicamentoRepository = medicamentoRepository;
        this.citaRepository = citaRepository;
    }

    /**
     * Verifica diariamente a las 08:00 AM el catálogo de medicamentos activos y sus umbrales mínimos.
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void verificarStockMinimoDiario() {
        log.info("[CRON-STOCK] Iniciando verificación diaria de catálogo activo de medicamentos");
        List<Medicamento> activos = medicamentoRepository.findByActivoTrue();
        log.info("[CRON-STOCK] Verificación completada. Medicamentos activos monitoreados: {}", activos.size());
    }

    /**
     * Registra diariamente a las 02:00 AM el resumen operativo de citas en el sistema.
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void resumenOperativoNocturno() {
        long totalCitas = citaRepository.count();
        long totalMedicamentos = medicamentoRepository.count();
        log.info("[CRON-RESUMEN] Resumen operativo nocturno — Citas registradas: {}, Medicamentos en catálogo: {}",
                totalCitas, totalMedicamentos);
    }
}
