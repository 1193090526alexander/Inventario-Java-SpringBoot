package com.helmer.inventario.usecase.demanda.impl;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.ProduccionDetalleRepository;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.DemandaCepaDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.mapper.kardex.KardexEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.demanda.ConsultarDemandaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Agrupa por cepa la demanda pendiente: líneas de CUALQUIER pedido (haya
 * marcado adelantar o no) que todavía no tienen un kardex reservado ni están
 * agrupadas (pooled) en una producción. {@code pedidoanticipado} solo decide
 * si el botón de reserva rápida aparece en la pantalla; enviar a producción
 * está disponible para toda la demanda pendiente, la haya pedido antes o no.
 * Junto a cada cepa trae el stock {@code DISPONIBLE} existente, para que la
 * pantalla decida si alcanza para reservar directo o hace falta una
 * producción nueva.
 */
@Service
public class ConsultarDemandaUseCaseImpl implements ConsultarDemandaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarDemandaUseCaseImpl.class);

    private final DetallePedidoRepository detallePedidoRepository;
    private final KardexRepository kardexRepository;
    private final ProduccionDetalleRepository produccionDetalleRepository;
    private final CepaEntityMapper cepaEntityMapper;
    private final KardexEntityMapper kardexEntityMapper;

    public ConsultarDemandaUseCaseImpl(
            DetallePedidoRepository detallePedidoRepository,
            KardexRepository kardexRepository,
            ProduccionDetalleRepository produccionDetalleRepository,
            CepaEntityMapper cepaEntityMapper,
            KardexEntityMapper kardexEntityMapper) {
        this.detallePedidoRepository = detallePedidoRepository;
        this.kardexRepository = kardexRepository;
        this.produccionDetalleRepository = produccionDetalleRepository;
        this.cepaEntityMapper = cepaEntityMapper;
        this.kardexEntityMapper = kardexEntityMapper;
    }

    @Override
    public List<DemandaCepaDomain> execute() {
        try {
            List<DetallePedidoEntity> pendientes = detallePedidoRepository.findAll().stream()
                    .filter(this::estaPendiente)
                    .toList();

            Map<String, List<DetallePedidoEntity>> porCepa = new LinkedHashMap<>();
            for (DetallePedidoEntity detalle : pendientes) {
                porCepa.computeIfAbsent(detalle.getCepa().getIdcepa(), id -> new java.util.ArrayList<>()).add(detalle);
            }

            return porCepa.values().stream()
                    .map(this::construirDemandaCepa)
                    .sorted(Comparator.comparing(demanda -> demanda.getCepa().getIdcepa()))
                    .toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio consultando la demanda", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la demanda pendiente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado consultando la demanda", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la demanda pendiente");
        }
    }

    private boolean estaPendiente(DetallePedidoEntity detalle) {
        boolean yaReservado = kardexRepository.existsByDetalleIddetalleAndTipoKardex(detalle.getIddetalle(), TipoKardex.RESERVADO);
        boolean yaPooled = produccionDetalleRepository.existsByDetalleIddetalle(detalle.getIddetalle());
        return !yaReservado && !yaPooled;
    }

    private DemandaCepaDomain construirDemandaCepa(List<DetallePedidoEntity> detallesDeLaCepa) {
        CepaEntity cepa = detallesDeLaCepa.get(0).getCepa();
        int cantidadPendiente = detallesDeLaCepa.stream().mapToInt(DetallePedidoEntity::getCantidad).sum();
        List<com.helmer.inventario.domain.KardexDomain> disponible = kardexRepository
                .findByProduccionCepaIdcepaAndTipoKardex(cepa.getIdcepa(), TipoKardex.DISPONIBLE).stream()
                .map(kardexEntityMapper::toDomain)
                .toList();
        List<com.helmer.inventario.domain.DemandaDetalleDomain> pendientes = detallesDeLaCepa.stream()
                .map(detalle -> new com.helmer.inventario.domain.DemandaDetalleDomain(
                        detalle.getIddetalle(),
                        detalle.getPedido().getIdpedido(),
                        detalle.getPedido().getCliente().getIdcliente(),
                        detalle.getCantidad()
                ))
                .toList();

        return DemandaCepaDomain.builder()
                .cepa(cepaEntityMapper.toDomain(cepa))
                .cantidadPendiente(cantidadPendiente)
                .pendientes(pendientes)
                .disponible(disponible)
                .build();
    }
}
