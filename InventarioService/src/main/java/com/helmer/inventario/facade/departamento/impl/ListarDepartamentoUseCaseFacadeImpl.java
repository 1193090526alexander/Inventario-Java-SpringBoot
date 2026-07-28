package com.helmer.inventario.facade.departamento.impl;

import com.helmer.inventario.DepartamentoDTO;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.facade.departamento.ListarDepartamentoUseCaseFacade;
import com.helmer.inventario.mapper.departmento.DepartamentoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.departamento.ListarDepartamentoUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ListarDepartamentoUseCaseFacadeImpl implements ListarDepartamentoUseCaseFacade {

     private final ListarDepartamentoUseCase listarDepartamentoUseCase;
     private final DepartamentoDtoMapper departamentoDtoMapper;

    public ListarDepartamentoUseCaseFacadeImpl(ListarDepartamentoUseCase listarDepartamentoUseCase, DepartamentoDtoMapper departamentoDtoMapper) {
        this.listarDepartamentoUseCase = listarDepartamentoUseCase;
        this.departamentoDtoMapper = departamentoDtoMapper;
    }

    @Override
    public List<DepartamentoDTO> execute(Optional<DepartamentoDTO> dto) {
        try {
            Optional<DepartamentoDomain> departamentoDomain = dto.map(departamentoDtoMapper::toDomain);
            return listarDepartamentoUseCase.execute(departamentoDomain)
                    .stream()
                    .map(departamentoDtoMapper::toDto)
                    .toList();
        }catch (ServiceCustomException exception) {
            throw exception;

        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró procesar la solicitud de listar Departamento"
            );
        }
    }
}
