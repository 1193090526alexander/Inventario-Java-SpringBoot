package com.helmer.inventario.usecase.departamento.impl;

import com.helmer.inventario.DepartamentoEntity;
import com.helmer.inventario.DepartamentoRepository;

import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.mapper.departmento.DepartamentoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.departamento.ListarDepartamentoUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ListarDepartamentoUseCaseImpl implements ListarDepartamentoUseCase {


    private final DepartamentoRepository departamentoRepository;
    private final DepartamentoEntityMapper departamentoEntityMapper;

    public ListarDepartamentoUseCaseImpl(DepartamentoRepository departamentoRepository, DepartamentoEntityMapper departamentoDtoMapper1) {
        this.departamentoRepository = departamentoRepository;
        this.departamentoEntityMapper = departamentoDtoMapper1;
    }

    @Override
    public List<DepartamentoDomain> execute(Optional<DepartamentoDomain> domain) {
        try {
            List<DepartamentoEntity> departamentoEntities = departamentoRepository.findAll();
            return departamentoEntities
                    .stream()
                    .map(departamentoEntityMapper::toDomain)
                    .toList();
        }catch (RepositoryCustomException exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró consultar la lista de países"
            );

        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "Ocurrió un error técnico consultando la lista de países"
            );
        }
    }
}
