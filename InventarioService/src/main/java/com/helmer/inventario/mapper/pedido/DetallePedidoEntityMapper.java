package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class DetallePedidoEntityMapper implements GenericEntityMapper<DetallePedidoDomain, DetallePedidoEntity> {

    private final CepaEntityMapper cepaEntityMapper;
    private final EstadoPedidoEntityMapper estadoPedidoEntityMapper;

    public DetallePedidoEntityMapper(CepaEntityMapper cepaEntityMapper, EstadoPedidoEntityMapper estadoPedidoEntityMapper) {
        this.cepaEntityMapper = cepaEntityMapper;
        this.estadoPedidoEntityMapper = estadoPedidoEntityMapper;
    }

    /**
     * No mapea cepa ni pedido: llegan como referencia desde el dominio, así
     * que el caso de uso resuelve las entidades reales y las asigna antes de
     * guardar. estadoDetallePedido solo se mapea si el dominio ya trae una
     * entidad de estado resuelta (los casos de uso que crean la línea desde
     * cero la asignan directo sobre la entidad, no a través de este mapper).
     */
    @Override
    public DetallePedidoEntity toEntity(DetallePedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        DetallePedidoEntity entity = new DetallePedidoEntity();
        entity.setIddetalle(domain.getIddetalle());
        entity.setCantidad(domain.getCantidad());
        if (domain.getEstadoDetallePedido() != null) {
            entity.setEstadoDetallePedido(estadoPedidoEntityMapper.toEntity(domain.getEstadoDetallePedido()));
        }

        return entity;
    }

    @Override
    public DetallePedidoDomain toDomain(DetallePedidoEntity entity) {
        if (entity == null) {
            return null;
        }

        CepaDomain cepaDomain = cepaEntityMapper.toDomain(entity.getCepa());

        return DetallePedidoDomain.builder()
                .iddetalle(entity.getIddetalle())
                .cepa(cepaDomain)
                .cantidad(entity.getCantidad())
                .estadoDetallePedido(estadoPedidoEntityMapper.toDomain(entity.getEstadoDetallePedido()))
                .build();
    }
}
