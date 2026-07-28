package com.helmer.inventario.mapper.estadoproduccion;

import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.domain.EstadoProduccionDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class EstadoProduccionEntityMapper implements GenericEntityMapper<EstadoProduccionDomain, EstadoProduccionEntity> {

    @Override
    public EstadoProduccionEntity toEntity(EstadoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        EstadoProduccionEntity entity = new EstadoProduccionEntity();
        entity.setIdestadoproduccion(domain.getIdestadoproduccion());
        entity.setNombre(domain.getNombre().trim());

        return entity;
    }

    @Override
    public EstadoProduccionDomain toDomain(EstadoProduccionEntity entity) {
        if (entity == null) {
            return null;
        }

        return EstadoProduccionDomain.builder()
                .idestadoproduccion(entity.getIdestadoproduccion())
                .nombre(entity.getNombre())
                .build();
    }
}
