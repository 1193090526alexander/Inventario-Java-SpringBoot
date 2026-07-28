package com.helmer.inventario.domain;

import java.util.UUID;

public class AsignarTransporteComando {

    private final String idespacho;
    private final UUID idempresatransportadora;
    private final UUID idsedetransportadora;
    private final String domiciliarionombre;
    private final String guiaenvio;
    private final String usuario;

    private AsignarTransporteComando(
            String idespacho, UUID idempresatransportadora, UUID idsedetransportadora, String domiciliarionombre, String guiaenvio, String usuario) {
        this.idespacho = idespacho;
        this.idempresatransportadora = idempresatransportadora;
        this.idsedetransportadora = idsedetransportadora;
        this.domiciliarionombre = domiciliarionombre;
        this.guiaenvio = guiaenvio;
        this.usuario = usuario;
    }

    public static AsignarTransporteComando de(
            String idespacho, UUID idempresatransportadora, UUID idsedetransportadora, String domiciliarionombre, String guiaenvio, String usuario) {
        return new AsignarTransporteComando(idespacho, idempresatransportadora, idsedetransportadora, domiciliarionombre, guiaenvio, usuario);
    }

    public String getIdespacho() {
        return idespacho;
    }

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public UUID getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public String getDomiciliarionombre() {
        return domiciliarionombre;
    }

    public String getGuiaenvio() {
        return guiaenvio;
    }

    public String getUsuario() {
        return usuario;
    }
}
