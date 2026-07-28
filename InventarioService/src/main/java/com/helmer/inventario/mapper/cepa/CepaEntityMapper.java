package com.helmer.inventario.mapper.cepa;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.especie.EspecieEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class CepaEntityMapper implements GenericEntityMapper<CepaDomain, CepaEntity> {

    private final EspecieEntityMapper especieEntityMapper;

    public CepaEntityMapper(EspecieEntityMapper especieEntityMapper) {
        this.especieEntityMapper = especieEntityMapper;
    }

    /**
     * No mapea especie: en el dominio llega como referencia (solo id, sin los demás
     * campos poblados), así que es responsabilidad del caso de uso resolver la
     * entidad real por id y asignarla sobre el resultado de este método antes de
     * guardar. Tampoco fija idcepa cuando es una cepa nueva: el consecutivo lo
     * calcula y asigna el caso de uso.
     */
    @Override
    public CepaEntity toEntity(CepaDomain domain) {
        if (domain == null) {
            return null;
        }

        CepaEntity entity = new CepaEntity();
        entity.setIdcepa(domain.getIdcepa());
        entity.setBlancobiologico(domain.getBlancobiologico().trim());
        entity.setEstado(domain.isEstado());

        return entity;
    }

    @Override
    public CepaDomain toDomain(CepaEntity entity) {
        if (entity == null) {
            return null;
        }

        EspecieDomain especieDomain = especieEntityMapper.toDomain(entity.getEspecie());

        return CepaDomain.builder()
                .idempresa(entity.getIdempresa())
                .idcepa(entity.getIdcepa())
                .especie(especieDomain)
                .blancobiologico(entity.getBlancobiologico())
                .estado(entity.isEstado())
                .build();
    }
}
