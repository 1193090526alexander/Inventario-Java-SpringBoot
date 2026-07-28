package com.helmer.inventario.facade.metodoproduccion.impl;

import com.helmer.inventario.MetodoProduccionDTO;
import com.helmer.inventario.facade.metodoproduccion.ListarMetodoProduccionUseCaseFacade;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.metodoproduccion.ListarMetodoProduccionUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarMetodoProduccionUseCaseFacadeImpl implements ListarMetodoProduccionUseCaseFacade {

    private final ListarMetodoProduccionUseCase listarMetodoProduccionUseCase;
    private final MetodoProduccionDtoMapper metodoProduccionDtoMapper;

    public ListarMetodoProduccionUseCaseFacadeImpl(ListarMetodoProduccionUseCase listarMetodoProduccionUseCase, MetodoProduccionDtoMapper metodoProduccionDtoMapper) {
        this.listarMetodoProduccionUseCase = listarMetodoProduccionUseCase;
        this.metodoProduccionDtoMapper = metodoProduccionDtoMapper;
    }

    @Override
    public List<MetodoProduccionDTO> execute(UUID idempresa) {
        try {
            return listarMetodoProduccionUseCase.execute(idempresa).stream().map(metodoProduccionDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar métodos de producción");
        }
    }
}
