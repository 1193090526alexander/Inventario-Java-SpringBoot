package com.helmer.inventario.usecase.sede.impl;

import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.SedeRepository;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.sede.SedeEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.sede.ListarSedeUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarSedeUseCaseImpl implements ListarSedeUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarSedeUseCaseImpl.class);

    private final SedeRepository sedeRepository;
    private final SedeEntityMapper sedeEntityMapper;

    public ListarSedeUseCaseImpl(SedeRepository sedeRepository, SedeEntityMapper sedeEntityMapper) {
        this.sedeRepository = sedeRepository;
        this.sedeEntityMapper = sedeEntityMapper;
    }

    @Override
    public List<SedeDomain> execute(UUID idcliente) {
        try {
            if (idcliente == null) {
                throw ServiceCustomException.createBusinessException(
                        "El id del cliente llegó nulo al listar sedes",
                        "Debe indicar el cliente del cual desea consultar las sedes"
                );
            }

            List<SedeEntity> sedeEntities = sedeRepository.findByClienteIdcliente(idcliente);
            return sedeEntities.stream().map(sedeEntityMapper::toDomain).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando sedes del cliente {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las sedes del cliente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando sedes del cliente {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las sedes del cliente");
        }
    }
}
