package com.helmer.inventario.mapper.despacho;

import com.helmer.inventario.DespachoDTO;
import com.helmer.inventario.DetalleDespachoDTO;
import com.helmer.inventario.DetalleDespachoLoteDTO;
import com.helmer.inventario.domain.DespachoDomain;
import com.helmer.inventario.domain.DetalleDespachoDomain;
import com.helmer.inventario.domain.DetalleDespachoLoteDomain;
import org.springframework.stereotype.Component;

@Component
public class DespachoDtoMapper {

    public DespachoDTO toDto(DespachoDomain domain) {
        if (domain == null) {
            return null;
        }
        var direccion = domain.getDireccionEnvio();
        return DespachoDTO.builder()
                .idespacho(domain.getIdespacho())
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .nombreCliente(domain.getNombreCliente())
                .estado(domain.getEstado())
                .fechaestimada(domain.getFechaestimada())
                .fechareal(domain.getFechareal())
                .cantidadtotalpendiente(domain.getCantidadtotalpendiente())
                .cantidadtotalconfirmada(domain.getCantidadtotalconfirmada())
                .direccion(direccion != null ? direccion.getDireccion() : null)
                .municipio(direccion != null ? direccion.getMunicipio() : null)
                .referencia(direccion != null ? direccion.getReferencia() : null)
                .nombreContacto(direccion != null ? direccion.getNombreContacto() : null)
                .telefonoContacto(direccion != null ? direccion.getTelefonoContacto() : null)
                .idresponsable(domain.getIdresponsable())
                .idvalidador(domain.getIdvalidador())
                .idempresatransportadora(domain.getIdempresatransportadora() != null ? domain.getIdempresatransportadora().toString() : null)
                .nombreEmpresaTransportadora(domain.getNombreEmpresaTransportadora())
                .idsedetransportadora(domain.getIdsedetransportadora() != null ? domain.getIdsedetransportadora().toString() : null)
                .nombreSedeTransportadora(domain.getNombreSedeTransportadora())
                .domiciliarionombre(domain.getDomiciliarionombre())
                .guiaenvio(domain.getGuiaenvio())
                .observaciones(domain.getObservaciones())
                .fechacreacion(domain.getFechacreacion())
                .creadopor(domain.getCreadopor())
                .detalles(domain.getDetalles().stream().map(this::toDtoDetalle).toList())
                .build();
    }

    private DetalleDespachoDTO toDtoDetalle(DetalleDespachoDomain domain) {
        return DetalleDespachoDTO.builder()
                .iddetalledespacho(domain.getIddetalledespacho())
                .iddetallepedido(domain.getIddetallepedido())
                .idcepa(domain.getIdcepa())
                .especie(domain.getEspecie())
                .cantidadsolicitada(domain.getCantidadsolicitada())
                .cantidadpendiente(domain.getCantidadpendiente())
                .cantidadconfirmada(domain.getCantidadconfirmada())
                .estado(domain.getEstado())
                .observaciones(domain.getObservaciones())
                .lotes(domain.getLotes().stream().map(this::toDtoLote).toList())
                .build();
    }

    public DetalleDespachoLoteDTO toDtoLote(DetalleDespachoLoteDomain domain) {
        return DetalleDespachoLoteDTO.builder()
                .iddetalledespacholote(domain.getIddetalledespacholote())
                .idkardex(domain.getIdkardex())
                .lote(domain.getLote())
                .idcepa(domain.getIdcepa())
                .cantidadasignada(domain.getCantidadasignada())
                .build();
    }
}
