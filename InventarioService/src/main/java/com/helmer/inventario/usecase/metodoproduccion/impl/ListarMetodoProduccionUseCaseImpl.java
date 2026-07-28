package com.helmer.inventario.usecase.metodoproduccion.impl;

import com.helmer.inventario.MetodoProduccionEntity;
import com.helmer.inventario.MetodoProduccionRepository;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.metodoproduccion.ListarMetodoProduccionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarMetodoProduccionUseCaseImpl implements ListarMetodoProduccionUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarMetodoProduccionUseCaseImpl.class);

    private final MetodoProduccionRepository metodoProduccionRepository;
    private final MetodoProduccionEntityMapper metodoProduccionEntityMapper;

    public ListarMetodoProduccionUseCaseImpl(MetodoProduccionRepository metodoProduccionRepository, MetodoProduccionEntityMapper metodoProduccionEntityMapper) {
        this.metodoProduccionRepository = metodoProduccionRepository;
        this.metodoProduccionEntityMapper = metodoProduccionEntityMapper;
    }

    @Override
    public List<MetodoProduccionDomain> execute(UUID idempresa) {
        try {
            List<MetodoProduccionEntity> entities = metodoProduccionRepository.findByEmpresaIdempresa(idempresa);
            return entities.stream().map(metodoProduccionEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando métodos de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de métodos de producción");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando métodos de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de métodos de producción");
        }
    }
}
