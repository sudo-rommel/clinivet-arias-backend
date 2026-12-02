package com.clinivet.arias.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record MovimientoEntradaRequest(
        @NotNull(message = "El ID del medicamento es obligatorio")
        UUID medicamentoId,
        @NotBlank(message = "El número de lote es obligatorio")
        String numeroLote,
        @NotNull(message = "La fecha de vencimiento es obligatoria")
        LocalDate fechaVencimiento,
        @NotNull(message = "La cantidad es obligatoria")
        @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a cero")
        BigDecimal cantidad,
        BigDecimal precioUnitario,
        String motivo
) {}
