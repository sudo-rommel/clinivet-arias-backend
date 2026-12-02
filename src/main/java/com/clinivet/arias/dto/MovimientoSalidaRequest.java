package com.clinivet.arias.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record MovimientoSalidaRequest(
        @NotNull(message = "El ID del medicamento es obligatorio")
        UUID medicamentoId,
        @NotNull(message = "La cantidad es obligatoria")
        @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a cero")
        BigDecimal cantidad,
        String motivo,
        UUID consultaId
) {}
