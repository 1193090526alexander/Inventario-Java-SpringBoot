package com.helmer.inventario.mapper.sede;

import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class SedeEntityMapper implements GenericEntityMapper<SedeDomain, SedeEntity> {

    private final MunicipioEntityMapper municipioEntityMapper;

    public SedeEntityMapper(MunicipioEntityMapper municipioEntityMapper) {
        this.municipioEntityMapper = municipioEntityMapper;
    }

    /**
     * No mapea municipio ni cliente: en el dominio llegan como referencia (solo
     * id, sin los demás campos poblados), así que es responsabilidad del caso de
     * uso resolver la entidad real por id y asignarla sobre el resultado de este
     * método antes de guardar.
     */
    @Override
    public SedeEntity toEntity(SedeDomain domain) {
        if (domain == null) {
            return null;
        }

        SedeEntity entity = new SedeEntity();
        entity.setIdsede(domain.getIdsede());
        entity.setNombresede(domain.getNombresede().trim());
        entity.setDireccion(domain.getDireccion().trim());
        entity.setReferenciaespecifica(
                domain.getReferenciaespecifica() == null ? null : domain.getReferenciaespecifica().trim()
        );
        entity.setNombrecontacto(domain.getNombrecontacto().trim());
        entity.setTelefonocontacto(domain.getTelefonocontacto().trim());
        entity.setCorreocontacto(domain.getCorreocontacto().trim().toLowerCase());
        entity.setPrincipal(domain.isPrincipal());

        return entity;
    }

    @Override
    public SedeDomain toDomain(SedeEntity entity) {
        if (entity == null) {
            return null;
        }

        MunicipioDomain municipioDomain = municipioEntityMapper.toDomain(entity.getMunicipio());

        return SedeDomain.builder()
                .idsede(entity.getIdsede())
                .nombresede(entity.getNombresede())
                .municipio(municipioDomain)
                .direccion(entity.getDireccion())
                .referenciaespecifica(entity.getReferenciaespecifica())
                .nombrecontacto(entity.getNombrecontacto())
                .telefonocontacto(entity.getTelefonocontacto())
                .correocontacto(entity.getCorreocontacto())
                .principal(entity.isPrincipal())
                .idcliente(entity.getCliente() != null ? entity.getCliente().getIdcliente() : null)
                .build();
    }
}
