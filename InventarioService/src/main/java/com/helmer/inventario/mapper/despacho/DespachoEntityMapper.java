package com.helmer.inventario.mapper.despacho;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.domain.DespachoDomain;
import com.helmer.inventario.domain.DireccionEnvioDomain;
import org.springframework.stereotype.Component;

@Component
public class DespachoEntityMapper {

    private final DetalleDespachoEntityMapper detalleDespachoEntityMapper;

    public DespachoEntityMapper(DetalleDespachoEntityMapper detalleDespachoEntityMapper) {
        this.detalleDespachoEntityMapper = detalleDespachoEntityMapper;
    }

    public DespachoDomain toDomain(DespachoEntity entity) {
        if (entity == null) {
            return null;
        }
        DireccionEnvioDomain direccion = entity.getDireccionEnvio() == null
                ? null
                : new DireccionEnvioDomain(
                        entity.getDireccionEnvio().getDireccion(),
                        entity.getDireccionEnvio().getMunicipio(),
                        entity.getDireccionEnvio().getReferencia(),
                        entity.getDireccionEnvio().getNombreContacto(),
                        entity.getDireccionEnvio().getTelefonoContacto());

        return DespachoDomain.builder()
                .idespacho(entity.getIdespacho())
                .idpedido(entity.getPedido() != null ? entity.getPedido().getIdpedido() : null)
                .idcliente(entity.getPedido() != null ? entity.getPedido().getCliente().getIdcliente().toString() : null)
                .nombreCliente(entity.getPedido() != null ? entity.getPedido().getCliente().getFinca() : null)
                .estado(entity.getEstado().name())
                .fechaestimada(entity.getFechaestimada())
                .fechareal(entity.getFechareal())
                .cantidadtotalpendiente(entity.getCantidadtotalpendiente())
                .cantidadtotalconfirmada(entity.getCantidadtotalconfirmada())
                .direccionEnvio(direccion)
                .idresponsable(entity.getIdresponsable())
                .idvalidador(entity.getIdvalidador())
                .idempresatransportadora(entity.getEmpresaTransportadora() != null ? entity.getEmpresaTransportadora().getIdempresatransportadora() : null)
                .nombreEmpresaTransportadora(entity.getEmpresaTransportadora() != null ? entity.getEmpresaTransportadora().getNombre() : null)
                .idsedetransportadora(entity.getSedeTransportadora() != null ? entity.getSedeTransportadora().getIdsedetransportadora() : null)
                .nombreSedeTransportadora(entity.getSedeTransportadora() != null ? entity.getSedeTransportadora().getNombresede() : null)
                .domiciliarionombre(entity.getDomiciliarionombre())
                .guiaenvio(entity.getGuiaenvio())
                .observaciones(entity.getObservaciones())
                .fechacreacion(entity.getFechacreacion())
                .creadopor(entity.getCreadopor())
                .idempresa(entity.getEmpresa().getIdempresa())
                .detalles(entity.getDetalles().stream().map(detalleDespachoEntityMapper::toDomain).toList())
                .build();
    }
}
