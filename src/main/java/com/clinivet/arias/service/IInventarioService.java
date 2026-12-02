package com.clinivet.arias.service;

import com.clinivet.arias.dto.*;
import java.util.List;
import java.util.UUID;

public interface IInventarioService {

    ProductoInventarioResponse registrarProducto(ProductoCreateRequest request);

    List<ProductoInventarioResponse> listarProductos();

    MovimientoResponse registrarEntrada(MovimientoEntradaRequest request, String emailUsuario);

    List<MovimientoResponse> registrarSalida(MovimientoSalidaRequest request, String emailUsuario);

    List<AlertaInventarioResponse> obtenerAlertas();

    List<MovimientoResponse> listarMovimientos(UUID medicamentoId);
}
