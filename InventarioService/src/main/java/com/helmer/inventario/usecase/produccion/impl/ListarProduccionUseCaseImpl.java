package com.helmer.inventario.usecase.produccion.impl;

import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.domain.ProduccionDomain;
import com.helmer.inventario.mapper.produccion.ProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.produccion.ListarProduccionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarProduccionUseCaseImpl implements ListarProduccionUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarProduccionUseCaseImpl.class);

    private final ProduccionRepository produccionRepository;
    private final ProduccionEntityMapper produccionEntityMapper;

    public ListarProduccionUseCaseImpl(ProduccionRepository produccionRepository, ProduccionEntityMapper produccionEntityMapper) {
        this.produccionRepository = produccionRepository;
        this.produccionEntityMapper = produccionEntityMapper;
    }

    @Override
    public List<ProduccionDomain> execute(UUID idempresa) {
        try {
            List<ProduccionEntity> entities = produccionRepository.findByEmpresaIdempresa(idempresa);
            return entities.stream().map(produccionEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando producciones", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de producciones");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando producciones", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de producciones");
        }
    }
}
