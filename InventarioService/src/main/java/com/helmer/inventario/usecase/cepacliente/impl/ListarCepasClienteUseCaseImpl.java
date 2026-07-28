package com.helmer.inventario.usecase.cepacliente.impl;

import com.helmer.inventario.CepaClienteEntity;
import com.helmer.inventario.CepaClienteRepository;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepacliente.ListarCepasClienteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarCepasClienteUseCaseImpl implements ListarCepasClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarCepasClienteUseCaseImpl.class);

    private final CepaClienteRepository cepaClienteRepository;
    private final CepaEntityMapper cepaEntityMapper;

    public ListarCepasClienteUseCaseImpl(CepaClienteRepository cepaClienteRepository, CepaEntityMapper cepaEntityMapper) {
        this.cepaClienteRepository = cepaClienteRepository;
        this.cepaEntityMapper = cepaEntityMapper;
    }

    @Override
    public List<CepaDomain> execute(UUID idcliente) {
        try {
            if (idcliente == null) {
                throw ServiceCustomException.createBusinessException(
                        "El id del cliente llegó nulo al listar sus cepas",
                        "Debe indicar el cliente del cual desea consultar las cepas"
                );
            }

            List<CepaClienteEntity> relaciones = cepaClienteRepository.findByClienteIdcliente(idcliente);
            return relaciones.stream()
                    .map(CepaClienteEntity::getCepa)
                    .map(cepaEntityMapper::toDomain)
                    .toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando cepas del cliente {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las cepas del cliente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando cepas del cliente {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las cepas del cliente");
        }
    }
}
