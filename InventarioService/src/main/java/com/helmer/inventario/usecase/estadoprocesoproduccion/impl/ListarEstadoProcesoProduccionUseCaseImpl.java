package com.helmer.inventario.usecase.estadoprocesoproduccion.impl;

import com.helmer.inventario.EstadoProcesoProduccionRepository;
import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;
import com.helmer.inventario.mapper.estadoprocesoproduccion.EstadoProcesoProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadoprocesoproduccion.ListarEstadoProcesoProduccionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEstadoProcesoProduccionUseCaseImpl implements ListarEstadoProcesoProduccionUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEstadoProcesoProduccionUseCaseImpl.class);

    private final EstadoProcesoProduccionRepository estadoProcesoProduccionRepository;
    private final EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper;

    public ListarEstadoProcesoProduccionUseCaseImpl(
            EstadoProcesoProduccionRepository estadoProcesoProduccionRepository,
            EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper) {
        this.estadoProcesoProduccionRepository = estadoProcesoProduccionRepository;
        this.estadoProcesoProduccionEntityMapper = estadoProcesoProduccionEntityMapper;
    }

    @Override
    public List<EstadoProcesoProduccionDomain> execute(UUID idempresa) {
        try {
            return estadoProcesoProduccionRepository.findByEmpresaIdempresa(idempresa).stream()
                    .map(estadoProcesoProduccionEntityMapper::toDomain)
                    .toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando fases de proceso de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de fases de proceso");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando fases de proceso de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de fases de proceso");
        }
    }
}
