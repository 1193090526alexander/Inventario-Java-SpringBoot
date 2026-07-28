package com.helmer.inventario.facade.cliente.impl;

import com.helmer.inventario.EstadoClienteDTO;
import com.helmer.inventario.domain.CambioEstadoClienteComando;
import com.helmer.inventario.facade.cliente.EstadoClienteUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.EstadoClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EstadoClienteUseCaseFacadeImpl implements EstadoClienteUseCaseFacade {

    private final EstadoClienteUseCase estadoClienteUseCase;

    public EstadoClienteUseCaseFacadeImpl(EstadoClienteUseCase estadoClienteUseCase) {
        this.estadoClienteUseCase = estadoClienteUseCase;
    }

    @Override
    public String execute(EstadoClienteDTO dto) {
        try {
            CambioEstadoClienteComando comando = CambioEstadoClienteComando.de(dto.getIdcliente(), dto.isEstado());
            return estadoClienteUseCase.execute(comando);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de cambiar el estado del cliente");
        }
    }
}
