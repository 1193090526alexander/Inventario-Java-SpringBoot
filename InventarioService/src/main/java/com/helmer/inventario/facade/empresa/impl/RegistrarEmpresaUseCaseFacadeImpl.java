package com.helmer.inventario.facade.empresa.impl;

import com.helmer.inventario.RegistroEmpresaDTO;
import com.helmer.inventario.domain.RegistroEmpresaDomain;
import com.helmer.inventario.facade.empresa.RegistrarEmpresaUseCaseFacade;
import com.helmer.inventario.mapper.empresa.EmpresaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.RegistrarEmpresaUseCase;
import org.springframework.stereotype.Service;

@Service
public class RegistrarEmpresaUseCaseFacadeImpl implements RegistrarEmpresaUseCaseFacade {

    private final RegistrarEmpresaUseCase registrarEmpresaUseCase;
    private final EmpresaDtoMapper empresaDtoMapper;

    public RegistrarEmpresaUseCaseFacadeImpl(RegistrarEmpresaUseCase registrarEmpresaUseCase, EmpresaDtoMapper empresaDtoMapper) {
        this.registrarEmpresaUseCase = registrarEmpresaUseCase;
        this.empresaDtoMapper = empresaDtoMapper;
    }

    @Override
    public String execute(RegistroEmpresaDTO dto) {
        try {
            RegistroEmpresaDomain domain = empresaDtoMapper.toRegistroDomain(dto);
            return registrarEmpresaUseCase.execute(domain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar empresa");
        }
    }
}
