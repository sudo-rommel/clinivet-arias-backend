package com.clinivet.arias.service;

import java.util.UUID;

public interface IReporteService {

    byte[] generarReporteCitasExcel();

    byte[] generarReporteHistoriasExcel(UUID mascotaId);

    byte[] generarReporteInventarioExcel();

    byte[] generarReporteAlertasInventarioExcel();
}
