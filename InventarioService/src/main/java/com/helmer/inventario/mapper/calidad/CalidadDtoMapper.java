package com.helmer.inventario.mapper.calidad;

import com.helmer.inventario.CalidadDTO;
import com.helmer.inventario.domain.CalidadDomain;
import com.helmer.inventario.mapper.tipoanalisis.TipoAnalisisDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class CalidadDtoMapper {

    private final TipoAnalisisDtoMapper tipoAnalisisDtoMapper;

    public CalidadDtoMapper(TipoAnalisisDtoMapper tipoAnalisisDtoMapper) {
        this.tipoAnalisisDtoMapper = tipoAnalisisDtoMapper;
    }

    public CalidadDTO toDto(CalidadDomain domain) {
        if (domain == null) {
            return null;
        }

        return CalidadDTO.builder()
                .idcalidad(domain.getIdcalidad())
                .idop(domain.getIdop())
                .lote(domain.getLote())
                .tipoAnalisis(tipoAnalisisDtoMapper.toDto(domain.getTipoAnalisis()))
                .esporasml(domain.getEsporasml())
                .ufcml(domain.getUfcml())
                .dilucion(domain.getDilucion())
                .ncolonias(domain.getNcolonias())
                .ncoloniasdilucion(domain.getNcoloniasdilucion())
                .pureza(domain.getPureza())
                .observacion(domain.getObservacion())
                .usuarioanalisis(domain.getUsuarioanalisis())
                .fecharegistro(domain.getFecharegistro())
                .resultado(domain.getResultado())
                .fechaevaluacion(domain.getFechaevaluacion())
                .build();
    }
}
