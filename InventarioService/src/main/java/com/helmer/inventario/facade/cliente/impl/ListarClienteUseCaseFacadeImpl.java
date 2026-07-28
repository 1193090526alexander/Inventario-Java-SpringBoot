package com.helmer.inventario.facade.cliente.impl;

import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.facade.cliente.ListarClienteUseCaseFacade;
import com.helmer.inventario.mapper.cliente.ClienteDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.ListarClienteUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarClienteUseCaseFacadeImpl implements ListarClienteUseCaseFacade {

    private final ListarClienteUseCase listarClienteUseCase;
    private final ClienteDtoMapper clienteDtoMapper;

    public ListarClienteUseCaseFacadeImpl(ListarClienteUseCase listarClienteUseCase, ClienteDtoMapper clienteDtoMapper) {
        this.listarClienteUseCase = listarClienteUseCase;
        this.clienteDtoMapper = clienteDtoMapper;
    }

    @Override
    public List<ClienteDTO> execute(UUID idempresa) {
        try {
            return listarClienteUseCase.execute(idempresa)
                    .stream()
                    .map(clienteDtoMapper::toDto)
                    .toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró procesar la solicitud de listar clientes"
            );
        }
    }
}
