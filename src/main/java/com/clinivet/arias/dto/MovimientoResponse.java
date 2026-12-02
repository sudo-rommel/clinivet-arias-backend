package com.clinivet.arias.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MovimientoResponse(
        UUID id,
        UUID medicamentoId,
        String medicamentoNombre,
        String numeroLote,
        String tipo,
        BigDecimal cantidad,
        String motivo,
        String usuarioEmail,
        OffsetDateTime createdAt
) {}
