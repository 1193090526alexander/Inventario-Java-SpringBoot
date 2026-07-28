package com.helmer.inventario.mapper.empresatransportadora;

import com.helmer.inventario.EmpresaTransportadoraEntity;
import com.helmer.inventario.SedeTransportadoraEntity;
import com.helmer.inventario.domain.EmpresaTransportadoraDomain;
import com.helmer.inventario.domain.SedeTransportadoraDomain;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class EmpresaTransportadoraEntityMapper {

    private final MunicipioEntityMapper municipioEntityMapper;

    public EmpresaTransportadoraEntityMapper(MunicipioEntityMapper municipioEntityMapper) {
        this.municipioEntityMapper = municipioEntityMapper;
    }

    public EmpresaTransportadoraEntity toEntity(EmpresaTransportadoraDomain domain) {
        if (domain == null) {
            return null;
        }
        EmpresaTransportadoraEntity entity = new EmpresaTransportadoraEntity();
        entity.setNombre(domain.getNombre());
        entity.setNit(domain.getNit());
        entity.setTelefono(domain.getTelefono());
        entity.setCorreo(domain.getCorreo());
        entity.setActiva(true);
        return entity;
    }

    public EmpresaTransportadoraDomain toDomain(EmpresaTransportadoraEntity entity) {
        if (entity == null) {
            return null;
        }
        return EmpresaTransportadoraDomain.builder()
                .idempresatransportadora(entity.getIdempresatransportadora())
                .nombre(entity.getNombre())
                .nit(entity.getNit())
                .telefono(entity.getTelefono())
                .correo(entity.getCorreo())
                .activa(entity.isActiva())
                .sedes(entity.getSedes().stream().map(this::toDomainSede).toList())
                .build();
    }

    /** No mapea municipio: es una referencia (solo id) en el domain, el caso
     * de uso resuelve el MunicipioEntity real contra el catálogo y lo asigna
     * antes de guardar (mismo patrón que PedidoEntityMapper con sede). */
    public SedeTransportadoraEntity toEntitySede(SedeTransportadoraDomain domain) {
        if (domain == null) {
            return null;
        }
        SedeTransportadoraEntity entity = new SedeTransportadoraEntity();
        entity.setNombresede(domain.getNombresede());
        entity.setDireccion(domain.getDireccion());
        entity.setTelefono(domain.getTelefono());
        entity.setPersonacontacto(domain.getPersonacontacto());
        entity.setActiva(true);
        return entity;
    }

    public SedeTransportadoraDomain toDomainSede(SedeTransportadoraEntity entity) {
        if (entity == null) {
            return null;
        }
        return SedeTransportadoraDomain.builder()
                .idsedetransportadora(entity.getIdsedetransportadora())
                .idempresatransportadora(entity.getEmpresaTransportadora().getIdempresatransportadora())
                .nombresede(entity.getNombresede())
                .direccion(entity.getDireccion())
                .municipio(municipioEntityMapper.toDomain(entity.getMunicipio()))
                .telefono(entity.getTelefono())
                .personacontacto(entity.getPersonacontacto())
                .activa(entity.isActiva())
                .build();
    }
}
