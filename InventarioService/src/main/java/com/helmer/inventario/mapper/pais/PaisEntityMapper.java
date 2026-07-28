package com.helmer.inventario.mapper.pais;

import com.helmer.inventario.PaisEntity;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class PaisEntityMapper implements GenericEntityMapper<PaisDomain, PaisEntity> {

    @Override
    public PaisEntity toEntity(PaisDomain domain) {

        if (domain == null) {
            return null;
        }

        PaisEntity entity = new PaisEntity();
        entity.setIdpais(domain.getIdpais());
        entity.setNombre(domain.getNombre().trim().toUpperCase());

        return entity;
    }

    @Override
    public PaisDomain toDomain(PaisEntity entity) {

        if (entity == null) {
            return null;
        }

        // ✅ AQUÍ está la clave
        return PaisDomain.reconstruir(
                entity.getIdpais(),
                entity.getNombre()
        );
    }
}