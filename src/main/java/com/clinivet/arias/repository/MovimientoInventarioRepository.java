package com.clinivet.arias.repository;

import com.clinivet.arias.model.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, UUID> {

    List<MovimientoInventario> findAllByOrderByCreatedAtDesc();

    List<MovimientoInventario> findByLoteMedicamentoIdOrderByCreatedAtDesc(UUID medicamentoId);
}
