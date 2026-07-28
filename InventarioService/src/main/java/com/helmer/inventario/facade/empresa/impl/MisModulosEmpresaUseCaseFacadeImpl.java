package com.helmer.inventario.facade.empresa.impl;

import com.helmer.inventario.facade.empresa.MisModulosEmpresaUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.MisModulosEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MisModulosEmpresaUseCaseFacadeImpl implements MisModulosEmpresaUseCaseFacade {

    private final MisModulosEmpresaUseCase misModulosEmpresaUseCase;

    public MisModulosEmpresaUseCaseFacadeImpl(MisModulosEmpresaUseCase misModulosEmpresaUseCase) {
        this.misModulosEmpresaUseCase = misModulosEmpresaUseCase;
    }

    @Override
    public List<String> execute(UUID idempresa) {
        try {
            return misModulosEmpresaUseCase.execute(idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error consultando los módulos habilitados");
        }
    }
}
