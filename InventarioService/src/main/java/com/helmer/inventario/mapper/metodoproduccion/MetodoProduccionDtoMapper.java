package com.helmer.inventario.mapper.metodoproduccion;

import com.helmer.inventario.MetodoProduccionDTO;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class MetodoProduccionDtoMapper implements GenericDtoMapper<MetodoProduccionDTO, MetodoProduccionDomain> {

    @Override
    public MetodoProduccionDomain toDomain(MetodoProduccionDTO dto) {
        if (dto == null) {
            return null;
        }

        return MetodoProduccionDomain.builder()
                .nombre(dto.getNombre())
                .build();
    }

    @Override
    public MetodoProduccionDTO toDto(MetodoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        return MetodoProduccionDTO.builder()
                .idmetodoproduccion(domain.getIdmetodoproduccion())
                .nombre(domain.getNombre())
                .build();
    }
}
