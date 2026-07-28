package com.helmer.inventario.mapper.tipoanalisis;

import com.helmer.inventario.TipoAnalisisDTO;
import com.helmer.inventario.domain.TipoAnalisisDomain;
import org.springframework.stereotype.Component;

@Component
public class TipoAnalisisDtoMapper {

    public TipoAnalisisDomain toDomain(TipoAnalisisDTO dto) {
        if (dto == null) {
            return null;
        }

        return TipoAnalisisDomain.builder()
                .idtipoanalisis(dto.getIdtipoanalisis())
                .nombre(dto.getNombre())
                .build();
    }

    public TipoAnalisisDTO toDto(TipoAnalisisDomain domain) {
        if (domain == null) {
            return null;
        }

        return TipoAnalisisDTO.builder()
                .idtipoanalisis(domain.getIdtipoanalisis())
                .nombre(domain.getNombre())
                .build();
    }
}
