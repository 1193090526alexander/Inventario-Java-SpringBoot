package com.helmer.inventario.facade.cliente.impl;

import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.facade.cliente.RegistrarClienteUseCaseFacade;
import com.helmer.inventario.mapper.cliente.ClienteDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.RegistrarClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegistrarClienteUseCaseFacadeImpl implements RegistrarClienteUseCaseFacade {

    private final RegistrarClienteUseCase registrarClienteUseCase;
    private final ClienteDtoMapper clienteDtoMapper;

    public RegistrarClienteUseCaseFacadeImpl(RegistrarClienteUseCase registrarClienteUseCase, ClienteDtoMapper clienteDtoMapper) {
        this.registrarClienteUseCase = registrarClienteUseCase;
        this.clienteDtoMapper = clienteDtoMapper;
    }

    @Override
    public String execute(ClienteDTO dto, UUID idempresa) {
        try {
            ClienteDomain clienteDomain = clienteDtoMapper.toDomain(dto);
            return registrarClienteUseCase.execute(clienteDomain, idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar cliente");
        }
    }
}
