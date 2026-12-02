package com.clinivet.arias.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ProductoCreateRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        String nombre,
        String principioActivo,
        String concentracion,
        @NotBlank(message = "La unidad de medida es obligatoria")
        String unidadMedida,
        @NotNull(message = "El stock mínimo es obligatorio")
        @DecimalMin(value = "0.00", message = "El stock mínimo no puede ser negativo")
        BigDecimal stockMinimo
) {}
