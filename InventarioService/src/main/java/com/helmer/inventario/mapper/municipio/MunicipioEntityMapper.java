package com.helmer.inventario.mapper.municipio;

import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.departmento.DepartamentoEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class MunicipioEntityMapper implements GenericEntityMapper<MunicipioDomain, MunicipioEntity> {

    private final DepartamentoEntityMapper mapper;

    public MunicipioEntityMapper(DepartamentoEntityMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public MunicipioEntity toEntity(MunicipioDomain domain) {
        if (domain == null) {
            return null;
        }
        MunicipioEntity municipioEntity = new MunicipioEntity();
        municipioEntity.setNombre(domain.getNombre());
        municipioEntity.setIdmunicipio(domain.getIdmunicipio());
        municipioEntity.setDepartamento(mapper.toEntity(domain.getDepartamento()));
        return municipioEntity;
    }

    @Override
    public MunicipioDomain toDomain(MunicipioEntity entity) {
        if (entity == null) {
            return null;
        }

        DepartamentoDomain departamentoDomain = mapper.toDomain(entity.getDepartamento());

        return MunicipioDomain.reconstruir(
                entity.getIdmunicipio(),
                entity.getNombre(),
                departamentoDomain
        );
    }
}
