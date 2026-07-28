package com.helmer.inventario.domain;

import java.util.UUID;

public class CambioEstadoClienteComando {

    private final UUID idcliente;
    private final boolean estado;

    private CambioEstadoClienteComando(UUID idcliente, boolean estado) {
        this.idcliente = idcliente;
        this.estado = estado;
    }

    public static CambioEstadoClienteComando de(UUID idcliente, boolean estado) {
        return new CambioEstadoClienteComando(idcliente, estado);
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public boolean isEstado() {
        return estado;
    }
}
