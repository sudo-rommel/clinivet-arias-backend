package com.clinivet.arias.service.impl;

import com.clinivet.arias.dto.*;
import com.clinivet.arias.exception.ResourceNotFoundException;
import com.clinivet.arias.model.*;
import com.clinivet.arias.repository.*;
import com.clinivet.arias.service.IInventarioService;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InventarioServiceImpl implements IInventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioServiceImpl.class);

    private final MedicamentoRepository medicamentoRepository;
    private final LoteMedicamentoRepository loteRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConsultaRepository consultaRepository;

    public InventarioServiceImpl(MedicamentoRepository medicamentoRepository,
                                 LoteMedicamentoRepository loteRepository,
                                 MovimientoInventarioRepository movimientoRepository,
                                 UsuarioRepository usuarioRepository,
                                 ConsultaRepository consultaRepository) {
        this.medicamentoRepository = medicamentoRepository;
        this.loteRepository = loteRepository;
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
        this.consultaRepository = consultaRepository;
    }

    @Override
    @Transactional
    public ProductoInventarioResponse registrarProducto(ProductoCreateRequest request) {
        Preconditions.checkNotNull(request, "La solicitud de producto no puede ser nula");
        Medicamento med = new Medicamento();
        med.setNombre(StringUtils.trim(request.nombre()));
        med.setPrincipioActivo(StringUtils.trimToNull(request.principioActivo()));
        med.setPresentacion(StringUtils.trimToNull(request.concentracion()));
        med.setUnidadMedida(StringUtils.trim(request.unidadMedida()));
        med.setStockMinimo(request.stockMinimo());
        med.setActivo(true);
        Medicamento guardado = medicamentoRepository.save(med);
        log.info("Producto [{}] registrado con ID [{}] (RF-27)", guardado.getNombre(), guardado.getId());
        return mapearProducto(guardado, BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoInventarioResponse> listarProductos() {
        return medicamentoRepository.findByActivoTrue().stream()
                .map(med -> {
                    BigDecimal stockTotal = loteRepository.findByMedicamentoId(med.getId()).stream()
                            .map(LoteMedicamento::getCantidadActual)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return mapearProducto(med, stockTotal);
                })
                .toList();
    }

    @Override
    @Transactional
    public MovimientoResponse registrarEntrada(MovimientoEntradaRequest request, String emailUsuario) {
        Preconditions.checkNotNull(request, "La solicitud de entrada no puede ser nula");
        Medicamento med = medicamentoRepository.findById(request.medicamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado: " + request.medicamentoId()));
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + emailUsuario));

        String numLote = StringUtils.trim(request.numeroLote());
        LoteMedicamento lote = loteRepository.findByMedicamentoIdAndNumeroLote(med.getId(), numLote)
                .orElseGet(() -> {
                    LoteMedicamento nuevo = new LoteMedicamento();
                    nuevo.setMedicamento(med);
                    nuevo.setNumeroLote(numLote);
                    nuevo.setFechaVencimiento(request.fechaVencimiento());
                    nuevo.setCantidadInicial(BigDecimal.ZERO);
                    nuevo.setCantidadActual(BigDecimal.ZERO);
                    nuevo.setPrecioUnitario(request.precioUnitario());
                    return nuevo;
                });

        lote.setCantidadInicial(lote.getCantidadInicial().add(request.cantidad()));
        lote.setCantidadActual(lote.getCantidadActual().add(request.cantidad()));
        LoteMedicamento loteGuardado = loteRepository.save(lote);

        MovimientoInventario mov = new MovimientoInventario();
        mov.setLote(loteGuardado);
        mov.setTipo("ENTRADA");
        mov.setCantidad(request.cantidad());
        mov.setMotivo(StringUtils.defaultIfBlank(request.motivo(), "Ingreso de inventario"));
        mov.setUsuario(usuario);
        MovimientoInventario movGuardado = movimientoRepository.save(mov);

        log.info("Entrada de [{}] unidades al lote [{}] de [{}] (RF-29)",
                request.cantidad(), numLote, med.getNombre());
        return mapearMovimiento(movGuardado);
    }

    @Override
    @Transactional
    public List<MovimientoResponse> registrarSalida(MovimientoSalidaRequest request, String emailUsuario) {
        Preconditions.checkNotNull(request, "La solicitud de salida no puede ser nula");
        Medicamento med = medicamentoRepository.findById(request.medicamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado: " + request.medicamentoId()));
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + emailUsuario));

        Consulta consulta = null;
        if (request.consultaId() != null) {
            consulta = consultaRepository.findById(request.consultaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Consulta no encontrada: " + request.consultaId()));
        }

        // RF-32: Lotes ordenados por fecha de vencimiento ascendente (PEPS / FIFO)
        List<LoteMedicamento> lotesDisponibles = loteRepository
                .findByMedicamentoIdAndCantidadActualGreaterThanOrderByFechaVencimientoAsc(
                        med.getId(), BigDecimal.ZERO);

        BigDecimal stockDisponible = lotesDisponibles.stream()
                .map(LoteMedicamento::getCantidadActual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // RF-30/31: Validación de stock disponible (RN-05)
        if (stockDisponible.compareTo(request.cantidad()) < 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para " + med.getNombre()
                            + ". Disponible: " + stockDisponible + ", Solicitado: " + request.cantidad());
        }

        BigDecimal restante = request.cantidad();
        List<MovimientoResponse> movimientos = new ArrayList<>();

        for (LoteMedicamento lote : lotesDisponibles) {
            if (restante.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal descontar = lote.getCantidadActual().min(restante);
            lote.setCantidadActual(lote.getCantidadActual().subtract(descontar));
            loteRepository.save(lote);

            MovimientoInventario mov = new MovimientoInventario();
            mov.setLote(lote);
            mov.setTipo("SALIDA");
            mov.setCantidad(descontar);
            mov.setMotivo(StringUtils.defaultIfBlank(request.motivo(), "Salida de inventario (PEPS)"));
            mov.setConsulta(consulta);
            mov.setUsuario(usuario);
            movimientos.add(mapearMovimiento(movimientoRepository.save(mov)));

            restante = restante.subtract(descontar);
        }

        log.info("Salida PEPS de [{}] unidades de [{}] registrada en {} lote(s) (RF-30/32)",
                request.cantidad(), med.getNombre(), movimientos.size());
        return movimientos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertaInventarioResponse> obtenerAlertas() {
        List<AlertaInventarioResponse> alertas = new ArrayList<>();

        // RF-33: Alerta automática de stock mínimo
        for (ProductoInventarioResponse prod : listarProductos()) {
            if (Boolean.TRUE.equals(prod.bajoStock())) {
                alertas.add(new AlertaInventarioResponse(
                        "STOCK_BAJO",
                        prod.id(),
                        prod.nombre(),
                        "-",
                        prod.stockTotal(),
                        prod.stockMinimo(),
                        null
                ));
            }
        }

        // RF-34: Productos próximos a vencer (30 días)
        LocalDate limite = LocalDate.now().plusDays(30);
        List<LoteMedicamento> porVencer = loteRepository
                .findByCantidadActualGreaterThanAndFechaVencimientoLessThanEqualOrderByFechaVencimientoAsc(
                        BigDecimal.ZERO, limite);
        for (LoteMedicamento lote : porVencer) {
            alertas.add(new AlertaInventarioResponse(
                    "PROXIMO_VENCER",
                    lote.getMedicamento().getId(),
                    lote.getMedicamento().getNombre(),
                    lote.getNumeroLote(),
                    lote.getCantidadActual(),
                    lote.getMedicamento().getStockMinimo(),
                    lote.getFechaVencimiento()
            ));
        }

        return alertas;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarMovimientos(UUID medicamentoId) {
        List<MovimientoInventario> lista = (medicamentoId != null)
                ? movimientoRepository.findByLoteMedicamentoIdOrderByCreatedAtDesc(medicamentoId)
                : movimientoRepository.findAllByOrderByCreatedAtDesc();
        return lista.stream().map(this::mapearMovimiento).toList();
    }

    private ProductoInventarioResponse mapearProducto(Medicamento med, BigDecimal stockTotal) {
        boolean bajoStock = stockTotal.compareTo(med.getStockMinimo()) <= 0;
        return new ProductoInventarioResponse(
                med.getId(),
                med.getNombre(),
                med.getPrincipioActivo(),
                med.getPresentacion(),
                med.getUnidadMedida(),
                med.getStockMinimo(),
                stockTotal,
                bajoStock,
                med.getActivo()
        );
    }

    private MovimientoResponse mapearMovimiento(MovimientoInventario mov) {
        return new MovimientoResponse(
                mov.getId(),
                mov.getLote().getMedicamento().getId(),
                mov.getLote().getMedicamento().getNombre(),
                mov.getLote().getNumeroLote(),
                mov.getTipo(),
                mov.getCantidad(),
                mov.getMotivo(),
                mov.getUsuario().getEmail(),
                mov.getCreatedAt()
        );
    }
}
