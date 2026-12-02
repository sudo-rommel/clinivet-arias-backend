package com.clinivet.arias.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AlertaInventarioResponse(
        String tipoAlerta, // STOCK_BAJO | PROXIMO_VENCER
        UUID medicamentoId,
        String medicamentoNombre,
        String numeroLote,
        BigDecimal cantidadActual,
        BigDecimal stockMinimo,
        LocalDate fechaVencimiento
) {}
