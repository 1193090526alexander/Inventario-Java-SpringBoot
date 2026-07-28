package com.helmer.inventario.mapper.municipio;

import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.departmento.DepartamentoDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class MunicipioDtoMapper implements GenericDtoMapper<MunicipioDTO, MunicipioDomain> {

    private final DepartamentoDtoMapper mapper;

    public MunicipioDtoMapper(DepartamentoDtoMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public MunicipioDomain toDomain(MunicipioDTO dto) {
        if (dto == null) {
            return null;
        }
        DepartamentoDomain departamentoDomain = mapper.toDomain(dto.getDepartamento());

        return MunicipioDomain.crear(dto.getNombre(), departamentoDomain);
    }

    @Override
    public MunicipioDTO toDto(MunicipioDomain domain) {
        if (domain == null) {
            return null;
        }

        MunicipioDTO municipioDTO = new MunicipioDTO();
        municipioDTO.setIdmunicipio(domain.getIdmunicipio());
        municipioDTO.setNombre(domain.getNombre());
        municipioDTO.setDepartamento(mapper.toDto(domain.getDepartamento()));
        return municipioDTO;
    }
}
