package com.helmer.inventario.facade.pedido.impl;

import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.facade.pedido.RegistrarPedidoUseCaseFacade;
import com.helmer.inventario.mapper.pedido.PedidoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.RegistrarPedidoUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegistrarPedidoUseCaseFacadeImpl implements RegistrarPedidoUseCaseFacade {

    private final RegistrarPedidoUseCase registrarPedidoUseCase;
    private final PedidoDtoMapper pedidoDtoMapper;

    public RegistrarPedidoUseCaseFacadeImpl(RegistrarPedidoUseCase registrarPedidoUseCase, PedidoDtoMapper pedidoDtoMapper) {
        this.registrarPedidoUseCase = registrarPedidoUseCase;
        this.pedidoDtoMapper = pedidoDtoMapper;
    }

    @Override
    public String execute(PedidoDTO dto) {
        try {
            PedidoDomain pedidoDomain = pedidoDtoMapper.toDomain(dto);
            return registrarPedidoUseCase.execute(pedidoDomain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar pedido");
        }
    }
}
