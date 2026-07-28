package com.helmer.inventario.mapper.estadoprocesoproduccion;

import com.helmer.inventario.EstadoProcesoProduccionEntity;
import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;
import org.springframework.stereotype.Component;

@Component
public class EstadoProcesoProduccionEntityMapper {

    public EstadoProcesoProduccionEntity toEntity(EstadoProcesoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        EstadoProcesoProduccionEntity entity = new EstadoProcesoProduccionEntity();
        entity.setId(domain.getId());
        entity.setConvencion(domain.getConvencion().trim());
        entity.setSignificado(domain.getSignificado().trim());

        return entity;
    }

    public EstadoProcesoProduccionDomain toDomain(EstadoProcesoProduccionEntity entity) {
        if (entity == null) {
            return null;
        }

        return EstadoProcesoProduccionDomain.builder()
                .id(entity.getId())
                .convencion(entity.getConvencion())
                .significado(entity.getSignificado())
                .build();
    }
}
