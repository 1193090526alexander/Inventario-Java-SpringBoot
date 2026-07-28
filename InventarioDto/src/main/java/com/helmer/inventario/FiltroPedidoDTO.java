package com.helmer.inventario;

import java.util.UUID;

public class FiltroPedidoDTO {

    private UUID idcliente;
    private String idpedido;
    private String idcepa;
    private UUID idespecie;
    private UUID idempresa;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    public UUID getIdespecie() {
        return idespecie;
    }

    public void setIdespecie(UUID idespecie) {
        this.idespecie = idespecie;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(UUID idempresa) {
        this.idempresa = idempresa;
    }
}
