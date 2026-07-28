package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class DetallePedidoEntityMapper implements GenericEntityMapper<DetallePedidoDomain, DetallePedidoEntity> {

    private final CepaEntityMapper cepaEntityMapper;

    public DetallePedidoEntityMapper(CepaEntityMapper cepaEntityMapper) {
        this.cepaEntityMapper = cepaEntityMapper;
    }

    /**
     * No mapea cepa ni pedido: llegan como referencia desde el dominio, así
     * que el caso de uso resuelve las entidades reales y las asigna antes de
     * guardar.
     */
    @Override
    public DetallePedidoEntity toEntity(DetallePedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        DetallePedidoEntity entity = new DetallePedidoEntity();
        entity.setIddetalle(domain.getIddetalle());
        entity.setCantidad(domain.getCantidad());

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
                .build();
    }
}
