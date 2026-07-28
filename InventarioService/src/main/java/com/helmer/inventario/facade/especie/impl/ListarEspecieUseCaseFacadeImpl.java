package com.helmer.inventario.facade.especie.impl;

import com.helmer.inventario.EspecieDTO;
import com.helmer.inventario.facade.especie.ListarEspecieUseCaseFacade;
import com.helmer.inventario.mapper.especie.EspecieDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.especie.ListarEspecieUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarEspecieUseCaseFacadeImpl implements ListarEspecieUseCaseFacade {

    private final ListarEspecieUseCase listarEspecieUseCase;
    private final EspecieDtoMapper especieDtoMapper;

    public ListarEspecieUseCaseFacadeImpl(ListarEspecieUseCase listarEspecieUseCase, EspecieDtoMapper especieDtoMapper) {
        this.listarEspecieUseCase = listarEspecieUseCase;
        this.especieDtoMapper = especieDtoMapper;
    }

    @Override
    public List<EspecieDTO> execute(UUID idempresa) {
        try {
            return listarEspecieUseCase.execute(idempresa).stream().map(especieDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar especies");
        }
    }
}
