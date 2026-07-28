package com.helmer.inventario.facade.departamento.impl;

import com.helmer.inventario.DepartamentoDTO;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.facade.departamento.RegistrarDepartamentoUseCaseFacade;
import com.helmer.inventario.mapper.departmento.DepartamentoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.departamento.RegistrarDeopartamentoUseCase;
import org.springframework.stereotype.Service;

@Service
public class RegistrarDepartamentoUseCaseFacadeImpl implements RegistrarDepartamentoUseCaseFacade {

    private final RegistrarDeopartamentoUseCase registrarDeopartamentoUseCase;
    private final DepartamentoDtoMapper departamentoDtoMapper;

    public RegistrarDepartamentoUseCaseFacadeImpl(RegistrarDeopartamentoUseCase registrarDeopartamentoUseCase, DepartamentoDtoMapper departamentoDtoMapper) {
        this.registrarDeopartamentoUseCase = registrarDeopartamentoUseCase;
        this.departamentoDtoMapper = departamentoDtoMapper;
    }

    @Override
    public void execute(DepartamentoDTO dto) {
        try{
            DepartamentoDomain  departamentoDomain = departamentoDtoMapper.toDomain(dto);
            registrarDeopartamentoUseCase.execute(departamentoDomain);
        }catch (ServiceCustomException e) {
            throw e;
        }
        catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error registrando el departamento");
        }
    }
}
