package com.helmer.inventario;

import java.util.UUID;

public class EstadoBloqueoCarteraDTO {

    private UUID idcliente;
    private boolean bloqueoCartera;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public boolean isBloqueoCartera() {
        return bloqueoCartera;
    }

    public void setBloqueoCartera(boolean bloqueoCartera) {
        this.bloqueoCartera = bloqueoCartera;
    }
}
