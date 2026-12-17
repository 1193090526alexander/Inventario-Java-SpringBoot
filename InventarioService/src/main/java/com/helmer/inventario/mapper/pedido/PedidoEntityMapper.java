package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoEntityMapper;
import com.helmer.inventario.mapper.sede.SedeEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class PedidoEntityMapper implements GenericEntityMapper<PedidoDomain, PedidoEntity> {

    private final SedeEntityMapper sedeEntityMapper;
    private final EstadoPedidoEntityMapper estadoPedidoEntityMapper;
    private final DetallePedidoEntityMapper detallePedidoEntityMapper;

    public PedidoEntityMapper(
            SedeEntityMapper sedeEntityMapper,
            EstadoPedidoEntityMapper estadoPedidoEntityMapper,
            DetallePedidoEntityMapper detallePedidoEntityMapper) {
        this.sedeEntityMapper = sedeEntityMapper;
        this.estadoPedidoEntityMapper = estadoPedidoEntityMapper;
        this.detallePedidoEntityMapper = detallePedidoEntityMapper;
    }

    /**
     * No mapea cliente, sede, estadoPedido ni detalles: en el dominio llegan
     * como referencia (o se resuelven aparte), así que el caso de uso arma
     * esas asociaciones reales y las asigna sobre el resultado de este método
     * antes de guardar. Tampoco fija idpedido en un pedido nuevo: el
     * consecutivo anual lo calcula y asigna el caso de uso.
     */
    @Override
    public PedidoEntity toEntity(PedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        PedidoEntity entity = new PedidoEntity();
        entity.setIdpedido(domain.getIdpedido());
        entity.setFechasolicitud(domain.getFechasolicitud());
        entity.setFechaenvio(domain.getFechaenvio());
        entity.setPedidoanticipado(domain.isPedidoanticipado());
        entity.setEnviosparciales(domain.isEnviosparciales());

        return entity;
    }

    @Override
    public PedidoDomain toDomain(PedidoEntity entity) {
        if (entity == null) {
            return null;
        }

        SedeDomain sedeDomain = sedeEntityMapper.toDomain(entity.getSede());
        EstadoPedidoDomain estadoPedidoDomain = estadoPedidoEntityMapper.toDomain(entity.getEstadoPedido());

        return PedidoDomain.builder()
                .idpedido(entity.getIdpedido())
                .idcliente(entity.getCliente() != null ? entity.getCliente().getIdcliente() : null)
                .idempleado(entity.getIdempleado())
                .fechasolicitud(entity.getFechasolicitud())
                .sede(sedeDomain)
                .fechaenvio(entity.getFechaenvio())
                .estadoPedido(estadoPedidoDomain)
                .pedidoanticipado(entity.isPedidoanticipado())
                .enviosparciales(entity.isEnviosparciales())
                .detalles(entity.getDetalles().stream().map(detallePedidoEntityMapper::toDomain).toList())
                .build();
    }
}
