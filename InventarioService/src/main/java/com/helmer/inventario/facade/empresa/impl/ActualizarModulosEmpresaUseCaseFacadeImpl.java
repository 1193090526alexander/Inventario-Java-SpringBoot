package com.helmer.inventario.facade.empresa.impl;

import com.helmer.inventario.ActualizarModulosDTO;
import com.helmer.inventario.facade.empresa.ActualizarModulosEmpresaUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.ActualizarModulosEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ActualizarModulosEmpresaUseCaseFacadeImpl implements ActualizarModulosEmpresaUseCaseFacade {

    private final ActualizarModulosEmpresaUseCase actualizarModulosEmpresaUseCase;

    public ActualizarModulosEmpresaUseCaseFacadeImpl(ActualizarModulosEmpresaUseCase actualizarModulosEmpresaUseCase) {
        this.actualizarModulosEmpresaUseCase = actualizarModulosEmpresaUseCase;
    }

    @Override
    public String execute(UUID idempresa, ActualizarModulosDTO dto) {
        try {
            return actualizarModulosEmpresaUseCase.execute(idempresa, dto.getModulos());
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de actualizar módulos");
        }
    }
}
