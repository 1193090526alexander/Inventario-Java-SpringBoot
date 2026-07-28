package com.helmer.inventario.mapper.metodoproduccion;

import com.helmer.inventario.MetodoProduccionEntity;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class MetodoProduccionEntityMapper implements GenericEntityMapper<MetodoProduccionDomain, MetodoProduccionEntity> {

    /**
     * No fija idmetodoproduccion cuando es un método nuevo: el consecutivo
     * ("L0", "L1", ...) lo calcula y asigna el caso de uso.
     */
    @Override
    public MetodoProduccionEntity toEntity(MetodoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        MetodoProduccionEntity entity = new MetodoProduccionEntity();
        entity.setIdmetodoproduccion(domain.getIdmetodoproduccion());
        entity.setNombre(domain.getNombre().trim());

        return entity;
    }

    @Override
    public MetodoProduccionDomain toDomain(MetodoProduccionEntity entity) {
        if (entity == null) {
            return null;
        }

        return MetodoProduccionDomain.builder()
                .idmetodoproduccion(entity.getIdmetodoproduccion())
                .nombre(entity.getNombre())
                .build();
    }
}
