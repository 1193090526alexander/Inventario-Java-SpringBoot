package com.helmer.inventario.mapper.tpocultivo;

import com.helmer.inventario.PaisEntity;
import com.helmer.inventario.TipoCultivoEntity;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class TipoCultivoEntityMapper implements GenericEntityMapper<TipoCultivoDomain, TipoCultivoEntity> {

    @Override
    public TipoCultivoEntity toEntity(TipoCultivoDomain domain) {

        if (domain == null) {
            return null;
        }

        TipoCultivoEntity entity = new TipoCultivoEntity();
        entity.setIdtipocultivo(domain.getIdtipocultivo());
        entity.setTipo(domain.getTipo().trim());

        return entity;
    }

    @Override
    public TipoCultivoDomain toDomain(TipoCultivoEntity entity) {

        if (entity == null) {
            return null;
        }

        // ✅ AQUÍ está la clave
        return TipoCultivoDomain.reconstruir(
                entity.getIdtipocultivo(),
                entity.getTipo()
        );
    }
}