package com.helmer.inventario.domain;

import java.util.UUID;

public class DemandaDetalleDomain {

    private final UUID iddetalle;
    private final String idpedido;
    private final UUID idcliente;
    private final Integer cantidad;

    public DemandaDetalleDomain(UUID iddetalle, String idpedido, UUID idcliente, Integer cantidad) {
        this.iddetalle = iddetalle;
        this.idpedido = idpedido;
        this.idcliente = idcliente;
        this.cantidad = cantidad;
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public Integer getCantidad() {
        return cantidad;
    }
}
