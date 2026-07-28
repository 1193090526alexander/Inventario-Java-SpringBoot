package com.helmer.inventario.facade.empresa.impl;

import com.helmer.inventario.CambiarEstadoEmpresaDTO;
import com.helmer.inventario.facade.empresa.CambiarEstadoEmpresaUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.CambiarEstadoEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CambiarEstadoEmpresaUseCaseFacadeImpl implements CambiarEstadoEmpresaUseCaseFacade {

    private final CambiarEstadoEmpresaUseCase cambiarEstadoEmpresaUseCase;

    public CambiarEstadoEmpresaUseCaseFacadeImpl(CambiarEstadoEmpresaUseCase cambiarEstadoEmpresaUseCase) {
        this.cambiarEstadoEmpresaUseCase = cambiarEstadoEmpresaUseCase;
    }

    @Override
    public String execute(UUID idempresa, CambiarEstadoEmpresaDTO dto) {
        try {
            return cambiarEstadoEmpresaUseCase.execute(idempresa, dto.getActivo());
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de cambiar estado de empresa");
        }
    }
}
