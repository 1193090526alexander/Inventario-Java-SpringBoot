package com.helmer.inventario.usecase.calidad.impl;

import com.helmer.inventario.CalidadEntity;
import com.helmer.inventario.CalidadRepository;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.EstadoProduccionRepository;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.ProduccionDetalleEntity;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.ResultadoCalidad;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.EvaluarCalidadComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.calidad.EvaluarCalidadUseCase;
import com.helmer.inventario.usecase.pedido.impl.RecalculadorEstadoPedido;
import com.helmer.inventario.validator.calidad.CalidadValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Evalúa el análisis de calidad pendiente de una producción:
 * - ACEPTADA: genera el Kardex del lote, una fila por cada línea agrupada
 *   en la producción — RESERVADO si la línea tiene un pedido/cliente
 *   puntual, DISPONIBLE si es "relleno" sin dueño.
 * - RECHAZADA: la producción rechazada NO se modifica (queda como quedó,
 *   con su lote y fechas, para trazabilidad del intento) — se crea una
 *   producción nueva (OP nuevo, SIN_INICIAR) con las mismas líneas de
 *   pedido/cantidades para repetir el proceso.
 * En ambos casos el registro de Calidad queda con su resultado y fecha,
 * como historial del intento — no se borra ni se reemplaza.
 */
@Service
public class EvaluarCalidadUseCaseImpl implements EvaluarCalidadUseCase {

    private static final String ESTADO_SIN_INICIAR = "SIN_INICIAR";
    private static final String PREFIJO_OP = "OP-";
    private static final int LONGITUD_CONSECUTIVO_OP = 6;
    private static final String ESTADO_DETALLE_DISPONIBLE = "DISPONIBLE";
    private static final String ESTADO_DETALLE_EN_PRODUCCION = "EN_PRODUCCION";

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluarCalidadUseCaseImpl.class);

    private final CalidadRepository calidadRepository;
    private final ProduccionRepository produccionRepository;
    private final EstadoProduccionRepository estadoProduccionRepository;
    private final KardexRepository kardexRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final RecalculadorEstadoPedido recalculadorEstadoPedido;
    private final CalidadValidator calidadValidator;

    public EvaluarCalidadUseCaseImpl(
            CalidadRepository calidadRepository,
            ProduccionRepository produccionRepository,
            EstadoProduccionRepository estadoProduccionRepository,
            KardexRepository kardexRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            RecalculadorEstadoPedido recalculadorEstadoPedido,
            CalidadValidator calidadValidator) {
        this.calidadRepository = calidadRepository;
        this.produccionRepository = produccionRepository;
        this.estadoProduccionRepository = estadoProduccionRepository;
        this.kardexRepository = kardexRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.recalculadorEstadoPedido = recalculadorEstadoPedido;
        this.calidadValidator = calidadValidator;
    }

    @Override
    @Transactional
    public String execute(EvaluarCalidadComando comando) {
        try {
            CalidadEntity calidad = calidadRepository.findByProduccionIdopAndResultadoIsNull(comando.getIdop())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No hay un análisis de calidad pendiente para la producción " + comando.getIdop(),
                            "No hay un análisis pendiente de evaluar para esta producción"
                    ));

            ResultadoCalidad resultado = calidadValidator.validarEvaluar(comando.getResultado());

            calidad.setResultado(resultado);
            calidad.setFechaevaluacion(new Date());
            calidadRepository.save(calidad);

            ProduccionEntity produccion = calidad.getProduccion();
            if (resultado == ResultadoCalidad.ACEPTADA) {
                Date fechavencimiento = produccion.getFechavencimiento() != null
                        ? produccion.getFechavencimiento()
                        : comando.getFechavencimiento();
                if (fechavencimiento == null) {
                    throw ServiceCustomException.createBusinessException(
                            "La producción " + produccion.getIdop() + " no tiene fecha de vencimiento registrada",
                            "Esta producción se finalizó antes de esta actualización y no tiene fecha de vencimiento; "
                                    + "indique una para poder aceptar el lote"
                    );
                }
                produccion.setFechavencimiento(fechavencimiento);
                generarKardexDeLaProduccion(produccion);
                produccionRepository.save(produccion);
                marcarLineas(produccion, ESTADO_DETALLE_DISPONIBLE);
                return "Lote aceptado: se generó el inventario disponible/reservado";
            }

            String nuevoIdop = crearProduccionParaRedo(produccion);
            // Las líneas siguen enganchadas (ahora a la producción nueva, ver
            // crearProduccionParaRedo) y van a seguir avanzando con ella, así
            // que vuelven a EN_CALIDAD -> EN_PRODUCCION en vez de caer a
            // PENDIENTE (que las devolvería a la demanda sin producción).
            marcarLineas(produccion, ESTADO_DETALLE_EN_PRODUCCION);
            return "Lote rechazado: se creó la producción " + nuevoIdop + " para repetir el proceso";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio evaluando calidad para {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró evaluar el análisis de calidad. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado evaluando calidad para {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró evaluar el análisis de calidad. Por favor intente nuevamente");
        }
    }

    private void generarKardexDeLaProduccion(ProduccionEntity produccion) {
        List<KardexEntity> kardexNuevos = new ArrayList<>();
        for (ProduccionDetalleEntity detalleProduccion : produccion.getDetalles()) {
            KardexEntity kardex = new KardexEntity();
            kardex.setLote(produccion.getLote());
            kardex.setEmpresa(produccion.getEmpresa());
            kardex.setProduccion(produccion);
            kardex.setDetalle(detalleProduccion.getDetalle());
            kardex.setCantidad(detalleProduccion.getCantidad());
            kardex.setTipoKardex(detalleProduccion.getDetalle() != null ? TipoKardex.RESERVADO : TipoKardex.DISPONIBLE);
            kardex.setFechavencimiento(produccion.getFechavencimiento());
            kardexNuevos.add(kardex);
        }
        kardexRepository.saveAll(kardexNuevos);
    }

    /**
     * La producción rechazada queda intacta como quedó (mismo lote, mismas
     * fechas) para que su historial de calidad siga siendo legible; el redo
     * es una producción nueva con las mismas líneas de pedido/relleno
     * clonadas (mismo detalle/cantidad), lista para arrancar de cero.
     */
    private String crearProduccionParaRedo(ProduccionEntity original) {
        EstadoProduccionEntity sinIniciar = estadoProduccionRepository.findByEmpresaIdempresaAndNombreIgnoreCase(original.getEmpresa().getIdempresa(), ESTADO_SIN_INICIAR)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de producción " + ESTADO_SIN_INICIAR
                ));

        ProduccionEntity nueva = new ProduccionEntity();
        nueva.setIdop(generarSiguienteIdOp());
        nueva.setEmpresa(original.getEmpresa());
        nueva.setCepa(original.getCepa());
        nueva.setIdcepa(original.getIdcepa());
        nueva.setPedido(original.getPedido());
        nueva.setCliente(original.getCliente());
        nueva.setEstadoProduccion(sinIniciar);
        nueva.setIdprofesional(original.getIdprofesional());

        List<ProduccionDetalleEntity> detallesNuevos = new ArrayList<>();
        for (ProduccionDetalleEntity detalleOriginal : original.getDetalles()) {
            ProduccionDetalleEntity clon = new ProduccionDetalleEntity();
            clon.setProduccion(nueva);
            clon.setDetalle(detalleOriginal.getDetalle());
            clon.setCantidad(detalleOriginal.getCantidad());
            detallesNuevos.add(clon);
        }
        nueva.setDetalles(detallesNuevos);

        produccionRepository.save(nueva);
        return nueva.getIdop();
    }

    private String generarSiguienteIdOp() {
        int siguienteConsecutivo = produccionRepository.obtenerIdsConPrefijo(PREFIJO_OP).stream()
                .mapToInt(id -> Integer.parseInt(id.substring(PREFIJO_OP.length())))
                .max()
                .orElse(0) + 1;
        return PREFIJO_OP + String.format("%0" + LONGITUD_CONSECUTIVO_OP + "d", siguienteConsecutivo);
    }

    private void marcarLineas(ProduccionEntity produccion, String nombreEstado) {
        EstadoPedidoEntity estado = estadoPedidoRepository
                .findByEmpresaIdempresaAndNombreIgnoreCase(produccion.getEmpresa().getIdempresa(), nombreEstado)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + nombreEstado + "'. Verifique la siembra de datos en estadopedido"
                ));

        Map<String, com.helmer.inventario.PedidoEntity> pedidosTocados = new LinkedHashMap<>();
        for (ProduccionDetalleEntity detalleProduccion : produccion.getDetalles()) {
            DetallePedidoEntity detalle = detalleProduccion.getDetalle();
            if (detalle == null) {
                continue; // relleno sin pedido asociado
            }
            detalle.setEstadoDetallePedido(estado);
            detallePedidoRepository.save(detalle);
            pedidosTocados.putIfAbsent(detalle.getPedido().getIdpedido(), detalle.getPedido());
        }
        pedidosTocados.values().forEach(recalculadorEstadoPedido::recalcular);
    }
}
