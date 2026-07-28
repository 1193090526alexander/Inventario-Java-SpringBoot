package com.helmer.inventario.usecase.estadoproduccion.impl;

import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.EstadoProduccionRepository;
import com.helmer.inventario.domain.EstadoProduccionDomain;
import com.helmer.inventario.mapper.estadoproduccion.EstadoProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadoproduccion.ListarEstadoProduccionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEstadoProduccionUseCaseImpl implements ListarEstadoProduccionUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEstadoProduccionUseCaseImpl.class);

    private final EstadoProduccionRepository estadoProduccionRepository;
    private final EstadoProduccionEntityMapper estadoProduccionEntityMapper;

    public ListarEstadoProduccionUseCaseImpl(EstadoProduccionRepository estadoProduccionRepository, EstadoProduccionEntityMapper estadoProduccionEntityMapper) {
        this.estadoProduccionRepository = estadoProduccionRepository;
        this.estadoProduccionEntityMapper = estadoProduccionEntityMapper;
    }

    @Override
    public List<EstadoProduccionDomain> execute(UUID idempresa) {
        try {
            List<EstadoProduccionEntity> entities = estadoProduccionRepository.findByEmpresaIdempresa(idempresa);
            return entities.stream().map(estadoProduccionEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando estados de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de estados de producción");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando estados de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de estados de producción");
        }
    }
}
