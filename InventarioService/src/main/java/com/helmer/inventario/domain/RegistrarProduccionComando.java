package com.helmer.inventario.domain;

import java.util.List;
import java.util.UUID;

public class RegistrarProduccionComando {

    private final UUID idempresa;
    private final String idcepa;
    private final List<ItemProduccionComando> items;
    private final UUID idprofesional;

    private RegistrarProduccionComando(UUID idempresa, String idcepa, List<ItemProduccionComando> items, UUID idprofesional) {
        this.idempresa = idempresa;
        this.idcepa = idcepa;
        this.items = items;
        this.idprofesional = idprofesional;
    }

    public static RegistrarProduccionComando de(UUID idempresa, String idcepa, List<ItemProduccionComando> items, UUID idprofesional) {
        return new RegistrarProduccionComando(idempresa, idcepa, items, idprofesional);
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public List<ItemProduccionComando> getItems() {
        return items;
    }

    public UUID getIdprofesional() {
        return idprofesional;
    }
}
