package com.helmer.inventario.mapper.tipoanalisis;

import com.helmer.inventario.TipoAnalisisEntity;
import com.helmer.inventario.domain.TipoAnalisisDomain;
import org.springframework.stereotype.Component;

@Component
public class TipoAnalisisEntityMapper {

    public TipoAnalisisEntity toEntity(TipoAnalisisDomain domain) {
        if (domain == null) {
            return null;
        }

        TipoAnalisisEntity entity = new TipoAnalisisEntity();
        entity.setIdtipoanalisis(domain.getIdtipoanalisis());
        entity.setNombre(domain.getNombre().trim());

        return entity;
    }

    public TipoAnalisisDomain toDomain(TipoAnalisisEntity entity) {
        if (entity == null) {
            return null;
        }

        return TipoAnalisisDomain.builder()
                .idtipoanalisis(entity.getIdtipoanalisis())
                .nombre(entity.getNombre())
                .build();
    }
}
