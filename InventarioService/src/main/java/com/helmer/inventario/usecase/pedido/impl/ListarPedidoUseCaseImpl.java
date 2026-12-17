package com.helmer.inventario.usecase.pedido.impl;

import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.domain.FiltroPedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.mapper.pedido.PedidoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.ListarPedidoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarPedidoUseCaseImpl implements ListarPedidoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarPedidoUseCaseImpl.class);

    private final PedidoRepository pedidoRepository;
    private final PedidoEntityMapper pedidoEntityMapper;

    public ListarPedidoUseCaseImpl(PedidoRepository pedidoRepository, PedidoEntityMapper pedidoEntityMapper) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoEntityMapper = pedidoEntityMapper;
    }

    @Override
    public List<PedidoDomain> execute(FiltroPedidoDomain filtro) {
        try {
            FiltroPedidoDomain filtroEfectivo = filtro == null ? FiltroPedidoDomain.builder().build() : filtro;

            List<PedidoEntity> base = pedidoRepository.findByEmpresaIdempresa(filtroEfectivo.getIdempresa());

            return base.stream()
                    .filter(pedido -> coincideIdCliente(pedido, filtroEfectivo.getIdcliente()))
                    .filter(pedido -> coincideIdPedido(pedido, filtroEfectivo.getIdpedido()))
                    .filter(pedido -> coincideCepa(pedido, filtroEfectivo.getIdcepa()))
                    .filter(pedido -> coincideEspecie(pedido, filtroEfectivo.getIdespecie()))
                    .map(pedidoEntityMapper::toDomain)
                    .toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando pedidos", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los pedidos");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando pedidos", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los pedidos");
        }
    }

    private boolean coincideIdCliente(PedidoEntity pedido, UUID idcliente) {
        return idcliente == null || (pedido.getCliente() != null && idcliente.equals(pedido.getCliente().getIdcliente()));
    }

    private boolean coincideIdPedido(PedidoEntity pedido, String idpedido) {
        return idpedido == null || idpedido.isBlank() || pedido.getIdpedido().equalsIgnoreCase(idpedido.trim());
    }

    private boolean coincideCepa(PedidoEntity pedido, String idcepa) {
        if (idcepa == null || idcepa.isBlank()) {
            return true;
        }
        return pedido.getDetalles().stream()
                .anyMatch(detalle -> detalle.getCepa().getIdcepa().equalsIgnoreCase(idcepa.trim()));
    }

    private boolean coincideEspecie(PedidoEntity pedido, UUID idespecie) {
        if (idespecie == null) {
            return true;
        }
        return pedido.getDetalles().stream()
                .anyMatch(detalle -> idespecie.equals(detalle.getCepa().getEspecie().getIdespecie()));
    }
}
