package com.helmer.inventario.usecase.cliente.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.CambioEstadoClienteComando;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.mapper.cliente.ClienteEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.EstadoClienteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadoClienteUseCaseImpl implements EstadoClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(EstadoClienteUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final ClienteEntityMapper clienteEntityMapper;

    public EstadoClienteUseCaseImpl(ClienteRepository clienteRepository, ClienteEntityMapper clienteEntityMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteEntityMapper = clienteEntityMapper;
    }

    @Override
    @Transactional
    public String execute(CambioEstadoClienteComando comando) {
        try {
            if (comando == null || comando.getIdcliente() == null) {
                throw ServiceCustomException.createBusinessException(
                        "El id del cliente llegó nulo al cambiar el estado",
                        "Debe indicar el cliente al que desea cambiar el estado"
                );
            }

            ClienteEntity clienteEntity = clienteRepository.findById(comando.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + comando.getIdcliente(),
                            "El cliente indicado no existe"
                    ));

            ClienteDomain cliente = clienteEntityMapper.toDomain(clienteEntity);

            if (comando.isEstado()) {
                cliente.activar();
            } else {
                cliente.inactivar();
            }

            ClienteEntity clienteEntityActualizada = clienteEntityMapper.toEntity(cliente);
            clienteEntityActualizada.setMunicipio(clienteEntity.getMunicipio());
            clienteEntityActualizada.setTipoCultivo(clienteEntity.getTipoCultivo());

            clienteRepository.save(clienteEntityActualizada);

            return comando.isEstado() ? "Cliente activado exitosamente" : "Cliente inactivado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio cambiando estado del cliente {}", comando != null ? comando.getIdcliente() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado del cliente. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando estado del cliente {}", comando != null ? comando.getIdcliente() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado del cliente. Por favor intente nuevamente");
        }
    }
}
