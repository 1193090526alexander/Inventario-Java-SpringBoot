package com.helmer.inventario.facade.metodoproduccion.impl;

import com.helmer.inventario.MetodoProduccionDTO;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.facade.metodoproduccion.RegistrarMetodoProduccionUseCaseFacade;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.metodoproduccion.RegistrarMetodoProduccionUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegistrarMetodoProduccionUseCaseFacadeImpl implements RegistrarMetodoProduccionUseCaseFacade {

    private final RegistrarMetodoProduccionUseCase registrarMetodoProduccionUseCase;
    private final MetodoProduccionDtoMapper metodoProduccionDtoMapper;

    public RegistrarMetodoProduccionUseCaseFacadeImpl(RegistrarMetodoProduccionUseCase registrarMetodoProduccionUseCase, MetodoProduccionDtoMapper metodoProduccionDtoMapper) {
        this.registrarMetodoProduccionUseCase = registrarMetodoProduccionUseCase;
        this.metodoProduccionDtoMapper = metodoProduccionDtoMapper;
    }

    @Override
    public String execute(MetodoProduccionDTO dto, UUID idempresa) {
        try {
            MetodoProduccionDomain domain = metodoProduccionDtoMapper.toDomain(dto);
            return registrarMetodoProduccionUseCase.execute(domain, idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar método de producción");
        }
    }
}
