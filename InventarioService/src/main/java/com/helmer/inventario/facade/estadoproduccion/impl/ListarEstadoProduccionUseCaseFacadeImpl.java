package com.helmer.inventario.facade.estadoproduccion.impl;

import com.helmer.inventario.EstadoProduccionDTO;
import com.helmer.inventario.facade.estadoproduccion.ListarEstadoProduccionUseCaseFacade;
import com.helmer.inventario.mapper.estadoproduccion.EstadoProduccionDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadoproduccion.ListarEstadoProduccionUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarEstadoProduccionUseCaseFacadeImpl implements ListarEstadoProduccionUseCaseFacade {

    private final ListarEstadoProduccionUseCase listarEstadoProduccionUseCase;
    private final EstadoProduccionDtoMapper estadoProduccionDtoMapper;

    public ListarEstadoProduccionUseCaseFacadeImpl(ListarEstadoProduccionUseCase listarEstadoProduccionUseCase, EstadoProduccionDtoMapper estadoProduccionDtoMapper) {
        this.listarEstadoProduccionUseCase = listarEstadoProduccionUseCase;
        this.estadoProduccionDtoMapper = estadoProduccionDtoMapper;
    }

    @Override
    public List<EstadoProduccionDTO> execute(UUID idempresa) {
        try {
            return listarEstadoProduccionUseCase.execute(idempresa).stream().map(estadoProduccionDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar estados de producción");
        }
    }
}
