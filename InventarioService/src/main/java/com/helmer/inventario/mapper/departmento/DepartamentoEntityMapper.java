package com.helmer.inventario.mapper.departmento;

import com.helmer.inventario.DepartamentoEntity;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.pais.PaisEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class DepartamentoEntityMapper implements GenericEntityMapper<DepartamentoDomain, DepartamentoEntity> {

    private final PaisEntityMapper paisEntityMapper;

    public DepartamentoEntityMapper(PaisEntityMapper paisEntityMapper) {
        this.paisEntityMapper = paisEntityMapper;
    }

    @Override
    public DepartamentoEntity toEntity(DepartamentoDomain domain) {

        if (domain == null) {
            return null;
        }

        DepartamentoEntity entity = new DepartamentoEntity();
        entity.setIddepartamento(domain.getIddepartamento());
        entity.setNombre(domain.getNombre().trim().toUpperCase());
        entity.setPais(paisEntityMapper.toEntity(domain.getPais()));

        return entity;
    }

    @Override
    public DepartamentoDomain toDomain(DepartamentoEntity entity) {

        if (entity == null) {
            return null;
        }
        PaisDomain paisDomain = paisEntityMapper.toDomain(entity.getPais());
        // ✅ AQUÍ está la clave
        return DepartamentoDomain.reconstruir(
                entity.getIddepartamento(),
                entity.getNombre(),
                paisDomain
        );
    }
}