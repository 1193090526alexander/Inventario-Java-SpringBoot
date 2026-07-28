package com.helmer.inventario.facade.empresa.impl;

import com.helmer.inventario.EmpresaDTO;
import com.helmer.inventario.facade.empresa.ListarEmpresaUseCaseFacade;
import com.helmer.inventario.mapper.empresa.EmpresaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.ListarEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ListarEmpresaUseCaseFacadeImpl implements ListarEmpresaUseCaseFacade {

    private final ListarEmpresaUseCase listarEmpresaUseCase;
    private final EmpresaDtoMapper empresaDtoMapper;

    public ListarEmpresaUseCaseFacadeImpl(ListarEmpresaUseCase listarEmpresaUseCase, EmpresaDtoMapper empresaDtoMapper) {
        this.listarEmpresaUseCase = listarEmpresaUseCase;
        this.empresaDtoMapper = empresaDtoMapper;
    }

    @Override
    public List<EmpresaDTO> execute(Optional<EmpresaDTO> dto) {
        try {
            return listarEmpresaUseCase.execute(Optional.empty()).stream().map(empresaDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar empresas");
        }
    }
}
