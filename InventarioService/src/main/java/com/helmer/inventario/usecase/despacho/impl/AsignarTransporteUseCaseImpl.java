package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoLoteEntity;
import com.helmer.inventario.DetalleDespachoLoteRepository;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.EmpresaTransportadoraEntity;
import com.helmer.inventario.EmpresaTransportadoraRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoDetalleDespacho;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.SedeTransportadoraEntity;
import com.helmer.inventario.SedeTransportadoraRepository;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.AsignarTransporteComando;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.AsignarTransporteUseCase;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import com.helmer.inventario.usecase.pedido.impl.RecalculadorEstadoPedido;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * Paso 6 del flujo: asignar transportadora/sede/domiciliario/guía Y
 * confirmar el despacho son la misma acción ("al guardar, el estado cambia
 * a DESPACHADO" — no hay un paso de confirmación aparte). Esta es también
 * la ÚNICA operación de todo el módulo que escribe en Kardex (regla de
 * negocio: el inventario se descuenta solo cuando el despacho se confirma),
 * usando el mismo patrón de "partir el lote" que ya usa
 * ReservarDemandaUseCaseImpl.
 */
@Service
public class AsignarTransporteUseCaseImpl implements AsignarTransporteUseCase {

    private static final String ESTADO_DETALLE_ENVIADO = "ENVIADO";

    private static final Logger LOGGER = LoggerFactory.getLogger(AsignarTransporteUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final EmpresaTransportadoraRepository empresaTransportadoraRepository;
    private final SedeTransportadoraRepository sedeTransportadoraRepository;
    private final DetalleDespachoLoteRepository detalleDespachoLoteRepository;
    private final KardexRepository kardexRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final DespachoValidator despachoValidator;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;
    private final RecalculadorEstadoPedido recalculadorEstadoPedido;

    public AsignarTransporteUseCaseImpl(
            DespachoRepository despachoRepository,
            EmpresaTransportadoraRepository empresaTransportadoraRepository,
            SedeTransportadoraRepository sedeTransportadoraRepository,
            DetalleDespachoLoteRepository detalleDespachoLoteRepository,
            KardexRepository kardexRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            DespachoValidator despachoValidator,
            HistorialDespachoRegistrador historialDespachoRegistrador,
            RecalculadorEstadoPedido recalculadorEstadoPedido) {
        this.despachoRepository = despachoRepository;
        this.empresaTransportadoraRepository = empresaTransportadoraRepository;
        this.sedeTransportadoraRepository = sedeTransportadoraRepository;
        this.detalleDespachoLoteRepository = detalleDespachoLoteRepository;
        this.kardexRepository = kardexRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.despachoValidator = despachoValidator;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
        this.recalculadorEstadoPedido = recalculadorEstadoPedido;
    }

    @Override
    @Transactional
    public String execute(AsignarTransporteComando comando) {
        try {
            DespachoEntity despacho = despachoRepository.findById(comando.getIdespacho())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + comando.getIdespacho(),
                            "El despacho indicado no existe"
                    ));
            // Regla: "la guía de envío únicamente puede asignarse cuando el
            // despacho esté aprobado" -- se aplica exigiendo este estado
            // exacto antes de aceptar la guía.
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.LISTO_PARA_ENVIAR);

            EmpresaTransportadoraEntity transportadora = empresaTransportadoraRepository.findById(comando.getIdempresatransportadora())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una empresa transportadora con id: " + comando.getIdempresatransportadora(),
                            "La empresa transportadora indicada no existe"
                    ));
            if (!transportadora.getEmpresa().getIdempresa().equals(despacho.getEmpresa().getIdempresa())) {
                throw ServiceCustomException.createBusinessException(
                        "La transportadora " + transportadora.getIdempresatransportadora() + " no pertenece a la empresa del despacho " + despacho.getIdespacho(),
                        "La empresa transportadora indicada no existe"
                );
            }
            SedeTransportadoraEntity sede = sedeTransportadoraRepository.findById(comando.getIdsedetransportadora())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una sede transportadora con id: " + comando.getIdsedetransportadora(),
                            "La sede de la transportadora indicada no existe"
                    ));
            if (!sede.getEmpresaTransportadora().getIdempresatransportadora().equals(transportadora.getIdempresatransportadora())) {
                throw ServiceCustomException.createBusinessException(
                        "La sede " + sede.getIdsedetransportadora() + " no pertenece a la transportadora " + transportadora.getIdempresatransportadora(),
                        "Esa sede no pertenece a la transportadora seleccionada"
                );
            }

            EstadoDespacho estadoAnterior = despacho.getEstado();
            despacho.setEmpresaTransportadora(transportadora);
            despacho.setSedeTransportadora(sede);
            despacho.setDomiciliarionombre(comando.getDomiciliarionombre());
            despacho.setGuiaenvio(comando.getGuiaenvio());
            despacho.setFechareal(new Date());
            despacho.setEstado(EstadoDespacho.DESPACHADO);

            descontarKardex(despacho);

            for (var detalle : despacho.getDetalles()) {
                detalle.setEstado(EstadoDetalleDespacho.DESPACHADO);
            }

            despachoRepository.save(despacho);
            marcarLineasEnviadas(despacho.getPedido());
            historialDespachoRegistrador.registrar(despacho, estadoAnterior, comando.getUsuario(), "Guía de envío: " + comando.getGuiaenvio());

            return "Despacho " + despacho.getIdespacho() + " despachado con guía " + comando.getGuiaenvio();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado asignando transporte al despacho {}", comando.getIdespacho(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró asignar el transporte. Por favor intente nuevamente");
        }
    }

    /** Único punto de todo el módulo que escribe en Kardex: por cada lote
     * asignado, la fila de Kardex correspondiente pasa de RESERVADO a
     * DESPACHADO. Si el lote no se consumió por completo, se parte en dos
     * (igual que ReservarDemandaUseCaseImpl al reservar). */
    private void descontarKardex(DespachoEntity despacho) {
        List<DetalleDespachoLoteEntity> lotes = detalleDespachoLoteRepository.findByDespachoIdespacho(despacho.getIdespacho());
        for (DetalleDespachoLoteEntity lote : lotes) {
            KardexEntity kardex = lote.getKardex();
            if (lote.getCantidadasignada().equals(kardex.getCantidad())) {
                kardex.setTipoKardex(TipoKardex.DESPACHADO);
                kardexRepository.save(kardex);
            } else {
                kardex.setCantidad(kardex.getCantidad() - lote.getCantidadasignada());
                kardexRepository.save(kardex);

                KardexEntity despachadoEntity = new KardexEntity();
                despachadoEntity.setLote(kardex.getLote());
                despachadoEntity.setProduccion(kardex.getProduccion());
                despachadoEntity.setDetalle(kardex.getDetalle());
                despachadoEntity.setCantidad(lote.getCantidadasignada());
                despachadoEntity.setTipoKardex(TipoKardex.DESPACHADO);
                despachadoEntity.setFechavencimiento(kardex.getFechavencimiento());
                despachadoEntity.setFechamaximadespacho(kardex.getFechamaximadespacho());
                despachadoEntity.setEmpresa(kardex.getEmpresa());
                kardexRepository.save(despachadoEntity);
            }
        }
    }

    private void marcarLineasEnviadas(PedidoEntity pedido) {
        EstadoPedidoEntity estadoEnviado = estadoPedidoRepository.findByEmpresaIdempresaAndNombreIgnoreCase(
                        pedido.getEmpresa().getIdempresa(), ESTADO_DETALLE_ENVIADO)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + ESTADO_DETALLE_ENVIADO + "'. Verifique la siembra de datos en estadopedido"
                ));
        for (DetallePedidoEntity detalle : pedido.getDetalles()) {
            detalle.setEstadoDetallePedido(estadoEnviado);
            detallePedidoRepository.save(detalle);
        }
        recalculadorEstadoPedido.recalcular(pedido);
    }
}
