package com.helmer.inventario.usecase.estadopedido.impl;

import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadopedido.ListarEstadoPedidoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEstadoPedidoUseCaseImpl implements ListarEstadoPedidoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEstadoPedidoUseCaseImpl.class);

    private final EstadoPedidoRepository estadoPedidoRepository;
    private final EstadoPedidoEntityMapper estadoPedidoEntityMapper;

    public ListarEstadoPedidoUseCaseImpl(EstadoPedidoRepository estadoPedidoRepository, EstadoPedidoEntityMapper estadoPedidoEntityMapper) {
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.estadoPedidoEntityMapper = estadoPedidoEntityMapper;
    }

    @Override
    public List<EstadoPedidoDomain> execute(UUID idempresa) {
        try {
            List<EstadoPedidoEntity> estadoPedidoEntities = estadoPedidoRepository.findByEmpresaIdempresa(idempresa);
            return estadoPedidoEntities.stream().map(estadoPedidoEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando estados de pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de estados de pedido");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando estados de pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de estados de pedido");
        }
    }
}
