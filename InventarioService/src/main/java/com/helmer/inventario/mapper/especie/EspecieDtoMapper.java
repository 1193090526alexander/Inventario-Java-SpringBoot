package com.helmer.inventario.mapper.especie;

import com.helmer.inventario.EspecieDTO;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class EspecieDtoMapper implements GenericDtoMapper<EspecieDTO, EspecieDomain> {

    @Override
    public EspecieDomain toDomain(EspecieDTO dto) {
        if (dto == null) {
            return null;
        }

        return EspecieDomain.builder()
                .nombre(dto.getNombre())
                .build();
    }

    @Override
    public EspecieDTO toDto(EspecieDomain domain) {
        if (domain == null) {
            return null;
        }

        return EspecieDTO.builder()
                .idespecie(domain.getIdespecie())
                .nombre(domain.getNombre())
                .build();
    }
}
