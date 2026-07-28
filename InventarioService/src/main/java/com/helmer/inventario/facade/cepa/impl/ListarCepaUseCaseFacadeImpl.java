package com.helmer.inventario.facade.cepa.impl;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.facade.cepa.ListarCepaUseCaseFacade;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.ListarCepaUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarCepaUseCaseFacadeImpl implements ListarCepaUseCaseFacade {

    private final ListarCepaUseCase listarCepaUseCase;
    private final CepaDtoMapper cepaDtoMapper;

    public ListarCepaUseCaseFacadeImpl(ListarCepaUseCase listarCepaUseCase, CepaDtoMapper cepaDtoMapper) {
        this.listarCepaUseCase = listarCepaUseCase;
        this.cepaDtoMapper = cepaDtoMapper;
    }

    @Override
    public List<CepaDTO> execute(UUID idempresa) {
        try {
            return listarCepaUseCase.execute(idempresa).stream().map(cepaDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar cepas");
        }
    }
}
