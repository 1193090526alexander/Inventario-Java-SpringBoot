package com.helmer.inventario.facade.estadopedido.impl;

import com.helmer.inventario.EstadoPedidoDTO;
import com.helmer.inventario.facade.estadopedido.ListarEstadoPedidoUseCaseFacade;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadopedido.ListarEstadoPedidoUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarEstadoPedidoUseCaseFacadeImpl implements ListarEstadoPedidoUseCaseFacade {

    private final ListarEstadoPedidoUseCase listarEstadoPedidoUseCase;
    private final EstadoPedidoDtoMapper estadoPedidoDtoMapper;

    public ListarEstadoPedidoUseCaseFacadeImpl(ListarEstadoPedidoUseCase listarEstadoPedidoUseCase, EstadoPedidoDtoMapper estadoPedidoDtoMapper) {
        this.listarEstadoPedidoUseCase = listarEstadoPedidoUseCase;
        this.estadoPedidoDtoMapper = estadoPedidoDtoMapper;
    }

    @Override
    public List<EstadoPedidoDTO> execute(UUID idempresa) {
        try {
            return listarEstadoPedidoUseCase.execute(idempresa).stream().map(estadoPedidoDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar estados de pedido");
        }
    }
}
