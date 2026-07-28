package com.helmer.inventario.facade.sede.impl;

import com.helmer.inventario.SedeDTO;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.facade.sede.RegistrarSedeUseCaseFacade;
import com.helmer.inventario.mapper.sede.SedeDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.sede.RegistrarSedeUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegistrarSedeUseCaseFacadeImpl implements RegistrarSedeUseCaseFacade {

    private final RegistrarSedeUseCase registrarSedeUseCase;
    private final SedeDtoMapper sedeDtoMapper;

    public RegistrarSedeUseCaseFacadeImpl(RegistrarSedeUseCase registrarSedeUseCase, SedeDtoMapper sedeDtoMapper) {
        this.registrarSedeUseCase = registrarSedeUseCase;
        this.sedeDtoMapper = sedeDtoMapper;
    }

    @Override
    public String execute(SedeDTO dto) {
        try {
            SedeDomain sedeDomain = sedeDtoMapper.toDomain(dto);
            return registrarSedeUseCase.execute(sedeDomain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar sede");
        }
    }
}
