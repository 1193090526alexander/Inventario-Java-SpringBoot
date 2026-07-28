package com.helmer.inventario.usecase.cliente.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.mapper.cliente.ClienteEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.ListarClienteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarClienteUseCaseImpl implements ListarClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarClienteUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final ClienteEntityMapper clienteEntityMapper;

    public ListarClienteUseCaseImpl(ClienteRepository clienteRepository, ClienteEntityMapper clienteEntityMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteEntityMapper = clienteEntityMapper;
    }

    @Override
    public List<ClienteDomain> execute(UUID idempresa) {
        try {
            List<ClienteEntity> clienteEntities = clienteRepository.findByEmpresaIdempresa(idempresa);
            return clienteEntities
                    .stream()
                    .map(clienteEntityMapper::toDomain)
                    .toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando clientes", exception);
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró consultar la lista de clientes"
            );
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando clientes", exception);
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "Ocurrió un error técnico consultando la lista de clientes"
            );
        }
    }
}
