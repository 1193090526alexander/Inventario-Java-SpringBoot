package com.helmer.inventario.facade.especie.impl;

import com.helmer.inventario.EspecieDTO;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.facade.especie.RegistrarEspecieUseCaseFacade;
import com.helmer.inventario.mapper.especie.EspecieDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.especie.RegistrarEspecieUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegistrarEspecieUseCaseFacadeImpl implements RegistrarEspecieUseCaseFacade {

    private final RegistrarEspecieUseCase registrarEspecieUseCase;
    private final EspecieDtoMapper especieDtoMapper;

    public RegistrarEspecieUseCaseFacadeImpl(RegistrarEspecieUseCase registrarEspecieUseCase, EspecieDtoMapper especieDtoMapper) {
        this.registrarEspecieUseCase = registrarEspecieUseCase;
        this.especieDtoMapper = especieDtoMapper;
    }

    @Override
    public String execute(EspecieDTO dto, UUID idempresa) {
        try {
            EspecieDomain especieDomain = especieDtoMapper.toDomain(dto);
            return registrarEspecieUseCase.execute(especieDomain, idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar especie");
        }
    }
}
