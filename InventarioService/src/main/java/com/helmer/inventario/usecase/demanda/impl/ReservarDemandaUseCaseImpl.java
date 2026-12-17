package com.helmer.inventario.usecase.demanda.impl;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.ItemReservaComando;
import com.helmer.inventario.domain.ReservarKardexComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.demanda.ReservarDemandaUseCase;
import com.helmer.inventario.usecase.pedido.impl.RecalculadorEstadoPedido;
import com.helmer.inventario.validator.demanda.DemandaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * "Camino A" de la demanda: reserva stock ya existente (Kardex DISPONIBLE)
 * contra líneas de pedido puntuales, así sea repartiendo un mismo pedido
 * entre varios lotes o partiendo un lote entre varios pedidos. Cuando la
 * cantidad pedida no agota el lote, este parte el Kardex en dos filas (una
 * DISPONIBLE con el remanente, otra RESERVADA con lo asignado) en vez de
 * mutar cantidades a medias.
 */
@Service
public class ReservarDemandaUseCaseImpl implements ReservarDemandaUseCase {

    private static final String ESTADO_DETALLE_DISPONIBLE = "DISPONIBLE";

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservarDemandaUseCaseImpl.class);

    private final KardexRepository kardexRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final DemandaValidator demandaValidator;
    private final RecalculadorEstadoPedido recalculadorEstadoPedido;

    public ReservarDemandaUseCaseImpl(
            KardexRepository kardexRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            DemandaValidator demandaValidator,
            RecalculadorEstadoPedido recalculadorEstadoPedido) {
        this.kardexRepository = kardexRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.demandaValidator = demandaValidator;
        this.recalculadorEstadoPedido = recalculadorEstadoPedido;
    }

    @Override
    @Transactional
    public String execute(ReservarKardexComando comando) {
        try {
            demandaValidator.validarReservar(comando);
            validarNoExcedePendiente(comando);

            int reservados = 0;
            for (ItemReservaComando item : comando.getItems()) {
                reservarItem(item);
                reservados++;
            }

            return "Se reservaron " + reservados + " lote(s) de kardex";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio reservando kardex", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró reservar el kardex. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado reservando kardex", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró reservar el kardex. Por favor intente nuevamente");
        }
    }

    /**
     * El frontend ya limita esto con lo que sabe de la sesión actual del
     * modal, pero eso no cubre reservas ya confirmadas en peticiones
     * anteriores — sin este chequeo en el backend, dos reservas seguidas
     * (o una llamada directa a la API) podrían dejar más Kardex RESERVADO
     * del que el pedido realmente pidió.
     */
    private void validarNoExcedePendiente(ReservarKardexComando comando) {
        Map<UUID, Integer> solicitadoPorDetalle = comando.getItems().stream()
                .collect(Collectors.groupingBy(ItemReservaComando::getIddetalle, Collectors.summingInt(ItemReservaComando::getCantidad)));

        for (Map.Entry<UUID, Integer> entry : solicitadoPorDetalle.entrySet()) {
            UUID iddetalle = entry.getKey();
            DetallePedidoEntity detalle = detallePedidoRepository.findById(iddetalle)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una línea de pedido con id: " + iddetalle,
                            "La línea de pedido a cubrir ya no existe"
                    ));
            Integer yaReservado = kardexRepository.sumCantidadByDetalleIddetalleAndTipoKardex(iddetalle, TipoKardex.RESERVADO);
            int totalTrasEstaReserva = (yaReservado == null ? 0 : yaReservado) + entry.getValue();
            if (totalTrasEstaReserva > detalle.getCantidad()) {
                throw ServiceCustomException.createBusinessException(
                        "La reserva solicitada (" + entry.getValue() + ") sumada a lo ya reservado (" + yaReservado
                                + ") supera lo pedido (" + detalle.getCantidad() + ") para el detalle " + iddetalle,
                        "La cantidad a reservar supera lo que falta por cubrir de esa línea del pedido"
                );
            }
        }
    }

    private void reservarItem(ItemReservaComando item) {
        KardexEntity kardex = kardexRepository.findById(item.getIdkardex())
                .orElseThrow(() -> ServiceCustomException.createBusinessException(
                        "No existe un kardex con id: " + item.getIdkardex(),
                        "Uno de los lotes seleccionados ya no existe"
                ));

        if (kardex.getTipoKardex() != TipoKardex.DISPONIBLE) {
            throw ServiceCustomException.createBusinessException(
                    "El kardex " + item.getIdkardex() + " no está disponible (tipo actual: " + kardex.getTipoKardex() + ")",
                    "El lote " + kardex.getLote() + " ya no está disponible"
            );
        }
        if (item.getCantidad() > kardex.getCantidad()) {
            throw ServiceCustomException.createBusinessException(
                    "Se pidió reservar " + item.getCantidad() + " del kardex " + item.getIdkardex() + " pero solo hay " + kardex.getCantidad(),
                    "El lote " + kardex.getLote() + " no tiene esa cantidad disponible"
            );
        }

        DetallePedidoEntity detalle = detallePedidoRepository.findById(item.getIddetalle())
                .orElseThrow(() -> ServiceCustomException.createBusinessException(
                        "No existe una línea de pedido con id: " + item.getIddetalle(),
                        "La línea de pedido a cubrir ya no existe"
                ));

        if (!detalle.getCepa().getIdcepa().equals(kardex.getProduccion().getCepa().getIdcepa())) {
            throw ServiceCustomException.createBusinessException(
                    "El kardex " + item.getIdkardex() + " es de una cepa distinta a la línea de pedido " + item.getIddetalle(),
                    "El lote seleccionado no es de la misma cepa que el pedido"
            );
        }

        if (item.getCantidad().equals(kardex.getCantidad())) {
            kardex.setTipoKardex(TipoKardex.RESERVADO);
            kardex.setDetalle(detalle);
            kardex.setFechamaximadespacho(detalle.getPedido().getFechaenvio());
            kardexRepository.save(kardex);
        } else {
            kardex.setCantidad(kardex.getCantidad() - item.getCantidad());
            kardexRepository.save(kardex);

            KardexEntity reservado = new KardexEntity();
            reservado.setLote(kardex.getLote());
            reservado.setProduccion(kardex.getProduccion());
            reservado.setDetalle(detalle);
            reservado.setCantidad(item.getCantidad());
            reservado.setTipoKardex(TipoKardex.RESERVADO);
            reservado.setFechavencimiento(kardex.getFechavencimiento());
            reservado.setFechamaximadespacho(detalle.getPedido().getFechaenvio());
            reservado.setEmpresa(kardex.getEmpresa());
            kardexRepository.save(reservado);
        }

        marcarLineaDisponible(detalle);
    }

    /**
     * "Camino A": la línea salta directo de PENDIENTE a DISPONIBLE, sin
     * pasar por EN_PRODUCCION/EN_CALIDAD, porque el stock ya existía y se
     * reservó directo contra un lote de Kardex existente.
     */
    private void marcarLineaDisponible(DetallePedidoEntity detalle) {
        EstadoPedidoEntity estadoDisponible = estadoPedidoRepository
                .findByEmpresaIdempresaAndNombreIgnoreCase(detalle.getEmpresa().getIdempresa(), ESTADO_DETALLE_DISPONIBLE)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + ESTADO_DETALLE_DISPONIBLE + "'. Verifique la siembra de datos en estadopedido"
                ));
        detalle.setEstadoDetallePedido(estadoDisponible);
        detallePedidoRepository.save(detalle);
        recalculadorEstadoPedido.recalcular(detalle.getPedido());
    }
}
