package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.mapper.pedido.PedidoEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.ListarPedidosDespachablesUseCase;
import com.helmer.inventario.validator.despacho.VerificadorDisponibilidadPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Paso 2 (el selector "Agregar pedido"): un pedido aparece aquí solo si NO
 * está cancelado/ya enviado/ya entregado, está 100% disponible en Kardex
 * (VerificadorDisponibilidadPedido) y no tiene otro despacho activo.
 */
@Service
public class ListarPedidosDespachablesUseCaseImpl implements ListarPedidosDespachablesUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarPedidosDespachablesUseCaseImpl.class);
    private static final Set<String> ESTADOS_NO_DESPACHABLES = Set.of("CANCELADO", "ENVIADO", "ENTREGADO");
    private static final List<EstadoDespacho> ESTADOS_DESPACHO_FINALES = List.of(EstadoDespacho.ENTREGADO, EstadoDespacho.CANCELADO);

    private final PedidoRepository pedidoRepository;
    private final DespachoRepository despachoRepository;
    private final VerificadorDisponibilidadPedido verificadorDisponibilidadPedido;
    private final PedidoEntityMapper pedidoEntityMapper;

    public ListarPedidosDespachablesUseCaseImpl(
            PedidoRepository pedidoRepository,
            DespachoRepository despachoRepository,
            VerificadorDisponibilidadPedido verificadorDisponibilidadPedido,
            PedidoEntityMapper pedidoEntityMapper) {
        this.pedidoRepository = pedidoRepository;
        this.despachoRepository = despachoRepository;
        this.verificadorDisponibilidadPedido = verificadorDisponibilidadPedido;
        this.pedidoEntityMapper = pedidoEntityMapper;
    }

    @Override
    public List<PedidoDomain> execute(UUID idempresa) {
        try {
            return pedidoRepository.findByEmpresaIdempresa(idempresa).stream()
                    .filter(this::esDespachable)
                    .map(pedidoEntityMapper::toDomain)
                    .toList();
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando pedidos despachables de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los pedidos disponibles para despachar");
        }
    }

    private boolean esDespachable(PedidoEntity pedido) {
        // Una reserva interna (sin cliente ni sede, a cargo de un empleado)
        // nunca se despacha: no tiene a quién enviarse.
        if (pedido.getCliente() == null) {
            return false;
        }
        if (pedido.getEstadoPedido() != null && ESTADOS_NO_DESPACHABLES.contains(pedido.getEstadoPedido().getNombre())) {
            return false;
        }
        if (!verificadorDisponibilidadPedido.esDespachable(pedido)) {
            return false;
        }
        return !despachoRepository.existsByPedidoIdpedidoAndEstadoNotIn(pedido.getIdpedido(), ESTADOS_DESPACHO_FINALES);
    }
}
