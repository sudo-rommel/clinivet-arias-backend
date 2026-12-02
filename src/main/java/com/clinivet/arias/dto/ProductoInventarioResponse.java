package com.clinivet.arias.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoInventarioResponse(
        UUID id,
        String nombre,
        String principioActivo,
        String concentracion,
        String unidadMedida,
        BigDecimal stockMinimo,
        BigDecimal stockTotal,
        Boolean bajoStock,
        Boolean activo
) {}
