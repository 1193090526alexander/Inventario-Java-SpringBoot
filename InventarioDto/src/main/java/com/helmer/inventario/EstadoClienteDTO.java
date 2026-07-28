package com.helmer.inventario;

import java.util.UUID;

public class EstadoClienteDTO {

    private UUID idcliente;
    private boolean estado;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }
}
