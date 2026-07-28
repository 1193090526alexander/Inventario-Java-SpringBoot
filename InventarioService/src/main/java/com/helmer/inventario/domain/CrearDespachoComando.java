package com.helmer.inventario.domain;

import java.util.Date;
import java.util.UUID;

public class CrearDespachoComando {

    private final UUID idempresa;
    private final Date fechaestimada;
    private final String idresponsable;
    private final String creadopor;

    private CrearDespachoComando(UUID idempresa, Date fechaestimada, String idresponsable, String creadopor) {
        this.idempresa = idempresa;
        this.fechaestimada = fechaestimada;
        this.idresponsable = idresponsable;
        this.creadopor = creadopor;
    }

    public static CrearDespachoComando de(UUID idempresa, Date fechaestimada, String idresponsable, String creadopor) {
        return new CrearDespachoComando(idempresa, fechaestimada, idresponsable, creadopor);
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public Date getFechaestimada() {
        return fechaestimada;
    }

    public String getIdresponsable() {
        return idresponsable;
    }

    public String getCreadopor() {
        return creadopor;
    }
}
