package com.helmer.inventario.facade.cliente.impl;

import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.facade.cliente.ActualizarClienteUseCaseFacade;
import com.helmer.inventario.mapper.cliente.ClienteDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.ActualizarClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ActualizarClienteUseCaseFacadeImpl implements ActualizarClienteUseCaseFacade {

    private final ActualizarClienteUseCase actualizarClienteUseCase;
    private final ClienteDtoMapper clienteDtoMapper;

    public ActualizarClienteUseCaseFacadeImpl(ActualizarClienteUseCase actualizarClienteUseCase, ClienteDtoMapper clienteDtoMapper) {
        this.actualizarClienteUseCase = actualizarClienteUseCase;
        this.clienteDtoMapper = clienteDtoMapper;
    }

    @Override
    public String execute(ClienteDTO dto) {
        try {
            ClienteDomain clienteDomain = clienteDtoMapper.toDomainActualizar(dto);
            return actualizarClienteUseCase.execute(clienteDomain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de actualizar cliente");
        }
    }
}
