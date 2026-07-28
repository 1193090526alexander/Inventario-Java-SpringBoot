package com.helmer.inventario.facade.cliente.impl;

import com.helmer.inventario.EstadoBloqueoCarteraDTO;
import com.helmer.inventario.domain.CambioBloqueoCarteraComando;
import com.helmer.inventario.facade.cliente.BloqueoCarteraClienteUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.BloqueoCarteraClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BloqueoCarteraClienteUseCaseFacadeImpl implements BloqueoCarteraClienteUseCaseFacade {

    private final BloqueoCarteraClienteUseCase bloqueoCarteraClienteUseCase;

    public BloqueoCarteraClienteUseCaseFacadeImpl(BloqueoCarteraClienteUseCase bloqueoCarteraClienteUseCase) {
        this.bloqueoCarteraClienteUseCase = bloqueoCarteraClienteUseCase;
    }

    @Override
    public String execute(EstadoBloqueoCarteraDTO dto) {
        try {
            CambioBloqueoCarteraComando comando = CambioBloqueoCarteraComando.de(dto.getIdcliente(), dto.isBloqueoCartera());
            return bloqueoCarteraClienteUseCase.execute(comando);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de cambiar bloqueo de cartera");
        }
    }
}
