package com.helmer.inventario.mapper.calidad;

import com.helmer.inventario.CalidadEntity;
import com.helmer.inventario.domain.CalidadDomain;
import com.helmer.inventario.mapper.tipoanalisis.TipoAnalisisEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class CalidadEntityMapper {

    private final TipoAnalisisEntityMapper tipoAnalisisEntityMapper;

    public CalidadEntityMapper(TipoAnalisisEntityMapper tipoAnalisisEntityMapper) {
        this.tipoAnalisisEntityMapper = tipoAnalisisEntityMapper;
    }

    public CalidadDomain toDomain(CalidadEntity entity) {
        if (entity == null) {
            return null;
        }

        return CalidadDomain.builder()
                .idcalidad(entity.getIdcalidad())
                .idop(entity.getProduccion().getIdop())
                .lote(entity.getLote())
                .tipoAnalisis(tipoAnalisisEntityMapper.toDomain(entity.getTipoAnalisis()))
                .esporasml(entity.getEsporasml())
                .ufcml(entity.getUfcml())
                .dilucion(entity.getDilucion())
                .ncolonias(entity.getNcolonias())
                .ncoloniasdilucion(entity.getNcoloniasdilucion())
                .pureza(entity.getPureza())
                .observacion(entity.getObservacion())
                .usuarioanalisis(entity.getUsuarioanalisis())
                .fecharegistro(entity.getFecharegistro())
                .resultado(entity.getResultado() != null ? entity.getResultado().name() : null)
                .fechaevaluacion(entity.getFechaevaluacion())
                .build();
    }
}
