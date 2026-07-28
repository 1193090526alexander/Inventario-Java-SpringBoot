package com.helmer.inventario.domain;

import java.util.UUID;

public class AsignarLoteComando {

    private final String idespacho;
    private final UUID iddetalledespacho;
    private final UUID idkardex;
    private final Integer cantidadasignada;
    private final String usuario;

    private AsignarLoteComando(String idespacho, UUID iddetalledespacho, UUID idkardex, Integer cantidadasignada, String usuario) {
        this.idespacho = idespacho;
        this.iddetalledespacho = iddetalledespacho;
        this.idkardex = idkardex;
        this.cantidadasignada = cantidadasignada;
        this.usuario = usuario;
    }

    public static AsignarLoteComando de(String idespacho, UUID iddetalledespacho, UUID idkardex, Integer cantidadasignada, String usuario) {
        return new AsignarLoteComando(idespacho, iddetalledespacho, idkardex, cantidadasignada, usuario);
    }

    public String getIdespacho() {
        return idespacho;
    }

    public UUID getIddetalledespacho() {
        return iddetalledespacho;
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public Integer getCantidadasignada() {
        return cantidadasignada;
    }

    public String getUsuario() {
        return usuario;
    }
}
