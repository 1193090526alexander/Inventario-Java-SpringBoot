package com.helmer.inventario.facade.cepacliente.impl;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.facade.cepacliente.ListarCepasClienteUseCaseFacade;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepacliente.ListarCepasClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ListarCepasClienteUseCaseFacadeImpl implements ListarCepasClienteUseCaseFacade {

    private final ListarCepasClienteUseCase listarCepasClienteUseCase;
    private final CepaDtoMapper cepaDtoMapper;

    public ListarCepasClienteUseCaseFacadeImpl(ListarCepasClienteUseCase listarCepasClienteUseCase, CepaDtoMapper cepaDtoMapper) {
        this.listarCepasClienteUseCase = listarCepasClienteUseCase;
        this.cepaDtoMapper = cepaDtoMapper;
    }

    @Override
    public List<CepaDTO> execute(UUID idcliente) {
        try {
            List<CepaDomain> cepas = listarCepasClienteUseCase.execute(idcliente);
            return cepas.stream().map(cepaDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar cepas del cliente");
        }
    }
}
