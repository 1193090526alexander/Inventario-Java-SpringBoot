package com.helmer.inventario.mapper.cliente;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.GenericEntityMapper;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class ClienteEntityMapper implements GenericEntityMapper<ClienteDomain, ClienteEntity> {

    private final TipoCultivoEntityMapper tipoCultivoEntityMapper;
    private final MunicipioEntityMapper municipioEntityMapper;

    public ClienteEntityMapper(TipoCultivoEntityMapper tipoCultivoEntityMapper, MunicipioEntityMapper municipioEntityMapper) {
        this.tipoCultivoEntityMapper = tipoCultivoEntityMapper;
        this.municipioEntityMapper = municipioEntityMapper;
    }

    /**
     * No mapea municipio ni tipoCultivo: en el dominio de Cliente estas asociaciones
     * suelen llegar como referencia (solo id, sin los demás campos poblados), así que
     * es responsabilidad del caso de uso resolver la entidad real por id y asignarla
     * sobre el resultado de este método antes de guardar.
     */
    @Override
    public ClienteEntity toEntity(ClienteDomain domain) {
        if (domain == null) {
            return null;
        }

        ClienteEntity entity = new ClienteEntity();
        entity.setIdcliente(domain.getIdcliente());
        entity.setFinca(domain.getFinca().trim());
        entity.setNit(domain.getNit().trim());
        entity.setContacto(domain.getContacto().trim());
        entity.setEmail(domain.getEmail().trim().toLowerCase());
        entity.setRepresentantelegal(domain.getRepresentantelegal().trim());
        entity.setCorreorepresentantelegal(domain.getCorreorepresentantelegal().trim().toLowerCase());
        entity.setDocumentorepresentante(domain.getDocumentorepresentante().trim());
        entity.setDireccion(domain.getDireccion().trim());
        entity.setFechainiciocontrato(domain.getFechainiciocontrato());
        entity.setFechainicioproduccion(domain.getFechainicioproduccion());
        entity.setContratovigente(domain.isContratovigente());
        entity.setEstado(domain.isEstado());
        entity.setBloqueo_cartera(domain.isBloqueo_cartera());

        return entity;
    }

    @Override
    public ClienteDomain toDomain(ClienteEntity entity) {
        if (entity == null) {
            return null;
        }

        MunicipioDomain municipioDomain = municipioEntityMapper.toDomain(entity.getMunicipio());
        TipoCultivoDomain tipoCultivoDomain = tipoCultivoEntityMapper.toDomain(entity.getTipoCultivo());

        return ClienteDomain.reconstruir(
                entity.getIdcliente(),
                entity.getFinca(),
                entity.getNit(),
                entity.getContacto(),
                entity.getEmail(),
                entity.getRepresentantelegal(),
                entity.getCorreorepresentantelegal(),
                entity.getDocumentorepresentante(),
                municipioDomain,
                entity.getDireccion(),
                entity.getFechainiciocontrato(),
                entity.getFechainicioproduccion(),
                tipoCultivoDomain,
                entity.isContratovigente(),
                entity.isEstado(),
                entity.isBloqueo_cartera()
        );
    }
}
