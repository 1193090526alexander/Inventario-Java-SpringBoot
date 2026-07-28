package com.helmer.inventario.facade.pedido.impl;

import com.helmer.inventario.FiltroPedidoDTO;
import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.domain.FiltroPedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.facade.pedido.ListarPedidoUseCaseFacade;
import com.helmer.inventario.mapper.pedido.PedidoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.ListarPedidoUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ListarPedidoUseCaseFacadeImpl implements ListarPedidoUseCaseFacade {

    private final ListarPedidoUseCase listarPedidoUseCase;
    private final PedidoDtoMapper pedidoDtoMapper;

    public ListarPedidoUseCaseFacadeImpl(ListarPedidoUseCase listarPedidoUseCase, PedidoDtoMapper pedidoDtoMapper) {
        this.listarPedidoUseCase = listarPedidoUseCase;
        this.pedidoDtoMapper = pedidoDtoMapper;
    }

    @Override
    public List<PedidoDTO> execute(FiltroPedidoDTO filtro) {
        try {
            FiltroPedidoDomain filtroDomain = FiltroPedidoDomain.builder()
                    .idcliente(filtro.getIdcliente())
                    .idpedido(filtro.getIdpedido())
                    .idcepa(filtro.getIdcepa())
                    .idespecie(filtro.getIdespecie())
                    .idempresa(filtro.getIdempresa())
                    .build();

            List<PedidoDomain> pedidos = listarPedidoUseCase.execute(filtroDomain);
            return pedidos.stream().map(pedidoDtoMapper::toDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar pedidos");
        }
    }
}
