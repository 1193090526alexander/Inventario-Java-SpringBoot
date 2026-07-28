package com.helmer.inventario.mapper.especie;

import com.helmer.inventario.EspecieEntity;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class EspecieEntityMapper implements GenericEntityMapper<EspecieDomain, EspecieEntity> {

    @Override
    public EspecieEntity toEntity(EspecieDomain domain) {
        if (domain == null) {
            return null;
        }

        EspecieEntity entity = new EspecieEntity();
        entity.setIdespecie(domain.getIdespecie());
        entity.setNombre(domain.getNombre().trim());

        return entity;
    }

    @Override
    public EspecieDomain toDomain(EspecieEntity entity) {
        if (entity == null) {
            return null;
        }

        return EspecieDomain.builder()
                .idespecie(entity.getIdespecie())
                .nombre(entity.getNombre())
                .build();
    }
}
