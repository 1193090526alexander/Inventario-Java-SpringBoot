package com.helmer.inventario.facade.empleado.impl;

import com.helmer.inventario.EmpleadoResumenDTO;
import com.helmer.inventario.domain.EmpleadoResumenDomain;
import com.helmer.inventario.facade.empleado.ListarEmpleadoUseCaseFacade;
import com.helmer.inventario.mapper.empleado.EmpleadoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empleado.ListarEmpleadoUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEmpleadoUseCaseFacadeImpl implements ListarEmpleadoUseCaseFacade {

    private final ListarEmpleadoUseCase listarEmpleadoUseCase;
    private final EmpleadoDtoMapper empleadoDtoMapper;

    public ListarEmpleadoUseCaseFacadeImpl(ListarEmpleadoUseCase listarEmpleadoUseCase, EmpleadoDtoMapper empleadoDtoMapper) {
        this.listarEmpleadoUseCase = listarEmpleadoUseCase;
        this.empleadoDtoMapper = empleadoDtoMapper;
    }

    @Override
    public List<EmpleadoResumenDTO> execute(UUID idempresa) {
        try {
            List<EmpleadoResumenDomain> empleados = listarEmpleadoUseCase.execute(idempresa);
            return empleados.stream().map(empleadoDtoMapper::toResumenDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar empleados");
        }
    }
}
