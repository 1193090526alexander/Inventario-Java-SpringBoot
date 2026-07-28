package com.helmer.inventario.facade.sede.impl;

import com.helmer.inventario.SedeDTO;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.facade.sede.ListarSedeUseCaseFacade;
import com.helmer.inventario.mapper.sede.SedeDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.sede.ListarSedeUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarSedeUseCaseFacadeImpl implements ListarSedeUseCaseFacade {

    private final ListarSedeUseCase listarSedeUseCase;
    private final SedeDtoMapper sedeDtoMapper;

    public ListarSedeUseCaseFacadeImpl(ListarSedeUseCase listarSedeUseCase, SedeDtoMapper sedeDtoMapper) {
        this.listarSedeUseCase = listarSedeUseCase;
        this.sedeDtoMapper = sedeDtoMapper;
    }

    @Override
    public List<SedeDTO> execute(UUID idcliente) {
        try {
            List<SedeDomain> sedes = listarSedeUseCase.execute(idcliente);
            return sedes.stream().map(sedeDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar sedes");
        }
    }
}
