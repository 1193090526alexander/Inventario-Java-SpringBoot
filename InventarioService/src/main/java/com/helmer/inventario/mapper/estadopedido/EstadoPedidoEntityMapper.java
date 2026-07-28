package com.helmer.inventario.mapper.estadopedido;

import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class EstadoPedidoEntityMapper implements GenericEntityMapper<EstadoPedidoDomain, EstadoPedidoEntity> {

    @Override
    public EstadoPedidoEntity toEntity(EstadoPedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        EstadoPedidoEntity entity = new EstadoPedidoEntity();
        entity.setIdestadopedido(domain.getIdestadopedido());
        entity.setNombre(domain.getNombre().trim());

        return entity;
    }

    @Override
    public EstadoPedidoDomain toDomain(EstadoPedidoEntity entity) {
        if (entity == null) {
            return null;
        }

        return EstadoPedidoDomain.builder()
                .idestadopedido(entity.getIdestadopedido())
                .nombre(entity.getNombre())
                .build();
    }
}
