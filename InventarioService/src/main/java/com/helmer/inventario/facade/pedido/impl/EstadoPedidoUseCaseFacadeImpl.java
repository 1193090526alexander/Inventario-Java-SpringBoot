package com.helmer.inventario.facade.pedido.impl;

import com.helmer.inventario.CambiarEstadoPedidoDTO;
import com.helmer.inventario.domain.CambioEstadoPedidoComando;
import com.helmer.inventario.facade.pedido.EstadoPedidoUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.EstadoPedidoUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EstadoPedidoUseCaseFacadeImpl implements EstadoPedidoUseCaseFacade {

    private final EstadoPedidoUseCase estadoPedidoUseCase;

    public EstadoPedidoUseCaseFacadeImpl(EstadoPedidoUseCase estadoPedidoUseCase) {
        this.estadoPedidoUseCase = estadoPedidoUseCase;
    }

    @Override
    public String execute(CambiarEstadoPedidoDTO dto) {
        try {
            CambioEstadoPedidoComando comando = CambioEstadoPedidoComando.de(dto.getIdpedido(), dto.getNombreEstado());
            return estadoPedidoUseCase.execute(comando);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de cambiar estado de pedido");
        }
    }
}
