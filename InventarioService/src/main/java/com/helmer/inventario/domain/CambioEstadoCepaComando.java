package com.helmer.inventario.domain;

import java.util.UUID;

public class CambioEstadoCepaComando {

    private final UUID idempresa;
    private final String idcepa;
    private final boolean estado;

    private CambioEstadoCepaComando(UUID idempresa, String idcepa, boolean estado) {
        this.idempresa = idempresa;
        this.idcepa = idcepa;
        this.estado = estado;
    }

    public static CambioEstadoCepaComando de(UUID idempresa, String idcepa, boolean estado) {
        return new CambioEstadoCepaComando(idempresa, idcepa, estado);
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public boolean isEstado() {
        return estado;
    }
}
