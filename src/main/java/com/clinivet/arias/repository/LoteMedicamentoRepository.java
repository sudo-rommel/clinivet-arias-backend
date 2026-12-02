package com.clinivet.arias.repository;

import com.clinivet.arias.model.LoteMedicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoteMedicamentoRepository extends JpaRepository<LoteMedicamento, UUID> {

    List<LoteMedicamento> findByMedicamentoIdAndCantidadActualGreaterThanOrderByFechaVencimientoAsc(
            UUID medicamentoId, BigDecimal cantidad);

    List<LoteMedicamento> findByMedicamentoId(UUID medicamentoId);

    Optional<LoteMedicamento> findByMedicamentoIdAndNumeroLote(UUID medicamentoId, String numeroLote);

    List<LoteMedicamento> findByCantidadActualGreaterThanAndFechaVencimientoLessThanEqualOrderByFechaVencimientoAsc(
            BigDecimal cantidad, LocalDate fechaLimite);
}
