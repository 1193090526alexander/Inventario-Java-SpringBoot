package com.helmer.inventario.facade.empleado.impl;

import com.helmer.inventario.EmpleadoDTO;
import com.helmer.inventario.domain.EmpleadoDomain;
import com.helmer.inventario.facade.empleado.RegistrarEmpleadoUseCaseFacade;
import com.helmer.inventario.mapper.empleado.EmpleadoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empleado.RegistrarEmpleadoUseCase;
import org.springframework.stereotype.Service;

@Service
public class RegistrarEmpleadoUseCaseFacadeImpl implements RegistrarEmpleadoUseCaseFacade {

    private final RegistrarEmpleadoUseCase registrarEmpleadoUseCase;
    private final EmpleadoDtoMapper empleadoDtoMapper;

    public RegistrarEmpleadoUseCaseFacadeImpl(RegistrarEmpleadoUseCase registrarEmpleadoUseCase, EmpleadoDtoMapper empleadoDtoMapper) {
        this.registrarEmpleadoUseCase = registrarEmpleadoUseCase;
        this.empleadoDtoMapper = empleadoDtoMapper;
    }

    @Override
    public String execute(EmpleadoDTO dto) {
        try {
            EmpleadoDomain domain = empleadoDtoMapper.toDomain(dto);
            return registrarEmpleadoUseCase.execute(domain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar empleado");
        }
    }
}
