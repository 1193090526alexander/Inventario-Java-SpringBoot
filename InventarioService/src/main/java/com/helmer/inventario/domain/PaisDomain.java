package com.helmer.inventario.domain;

import java.util.UUID;

public class PaisDomain {

    private final UUID idpais;
    private final String nombre;

    private PaisDomain(UUID idpais, String nombre) {
        this.idpais = idpais;
        this.nombre = nombre;
    }

    public static PaisDomain crear(String nombre) {
        return new PaisDomain(null, nombre);
    }


    public static PaisDomain reconstruir(UUID idpais, String nombre) {
        return new PaisDomain(idpais, nombre);
    }

    public UUID getIdpais() {
        return idpais;
    }

    public String getNombre() {
        return nombre;
    }
}