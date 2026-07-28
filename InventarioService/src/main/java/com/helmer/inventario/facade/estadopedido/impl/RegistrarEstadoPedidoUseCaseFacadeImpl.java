package com.helmer.inventario.facade.estadopedido.impl;

import com.helmer.inventario.EstadoPedidoDTO;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.facade.estadopedido.RegistrarEstadoPedidoUseCaseFacade;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadopedido.RegistrarEstadoPedidoUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegistrarEstadoPedidoUseCaseFacadeImpl implements RegistrarEstadoPedidoUseCaseFacade {

    private final RegistrarEstadoPedidoUseCase registrarEstadoPedidoUseCase;
    private final EstadoPedidoDtoMapper estadoPedidoDtoMapper;

    public RegistrarEstadoPedidoUseCaseFacadeImpl(RegistrarEstadoPedidoUseCase registrarEstadoPedidoUseCase, EstadoPedidoDtoMapper estadoPedidoDtoMapper) {
        this.registrarEstadoPedidoUseCase = registrarEstadoPedidoUseCase;
        this.estadoPedidoDtoMapper = estadoPedidoDtoMapper;
    }

    @Override
    public String execute(EstadoPedidoDTO dto, UUID idempresa) {
        try {
            EstadoPedidoDomain estadoPedidoDomain = estadoPedidoDtoMapper.toDomain(dto);
            return registrarEstadoPedidoUseCase.execute(estadoPedidoDomain, idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar estado de pedido");
        }
    }
}
