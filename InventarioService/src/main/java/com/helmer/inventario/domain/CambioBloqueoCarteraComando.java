package com.helmer.inventario.domain;

import java.util.UUID;

public class CambioBloqueoCarteraComando {

    private final UUID idcliente;
    private final boolean bloqueoCartera;

    private CambioBloqueoCarteraComando(UUID idcliente, boolean bloqueoCartera) {
        this.idcliente = idcliente;
        this.bloqueoCartera = bloqueoCartera;
    }

    public static CambioBloqueoCarteraComando de(UUID idcliente, boolean bloqueoCartera) {
        return new CambioBloqueoCarteraComando(idcliente, bloqueoCartera);
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public boolean isBloqueoCartera() {
        return bloqueoCartera;
    }
}
