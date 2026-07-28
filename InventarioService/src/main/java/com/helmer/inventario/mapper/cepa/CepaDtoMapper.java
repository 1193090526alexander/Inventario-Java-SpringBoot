package com.helmer.inventario.mapper.cepa;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.EspecieDTO;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.especie.EspecieDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class CepaDtoMapper implements GenericDtoMapper<CepaDTO, CepaDomain> {

    private final EspecieDtoMapper especieDtoMapper;

    public CepaDtoMapper(EspecieDtoMapper especieDtoMapper) {
        this.especieDtoMapper = especieDtoMapper;
    }

    /**
     * Usado al registrar una cepa nueva: idcepa lo asigna el caso de uso (consecutivo
     * IH01, IH02, ...) y el estado siempre nace en true, sin importar lo que traiga el
     * DTO. La especie se deja como referencia (solo id) para que el caso de uso la
     * hidrate contra su propio repositorio.
     */
    @Override
    public CepaDomain toDomain(CepaDTO dto) {
        if (dto == null) {
            return null;
        }

        return CepaDomain.builder()
                .especie(especieReferencia(dto.getEspecie()))
                .blancobiologico(dto.getBlancobiologico())
                .estado(true)
                .build();
    }

    @Override
    public CepaDTO toDto(CepaDomain domain) {
        if (domain == null) {
            return null;
        }

        return CepaDTO.builder()
                .idcepa(domain.getIdcepa())
                .especie(especieDtoMapper.toDto(domain.getEspecie()))
                .blancobiologico(domain.getBlancobiologico())
                .estado(domain.isEstado())
                .build();
    }

    private EspecieDomain especieReferencia(EspecieDTO especieDTO) {
        if (especieDTO == null) {
            return null;
        }
        return EspecieDomain.builder().idespecie(especieDTO.getIdespecie()).build();
    }
}
