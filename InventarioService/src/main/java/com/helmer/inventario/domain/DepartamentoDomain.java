package com.helmer.inventario.domain;

import java.util.UUID;

public class DepartamentoDomain {
    private UUID iddepartamento;
    private String nombre;
    private PaisDomain pais;

    public DepartamentoDomain(UUID idpais, String nombre, PaisDomain pais) {
        this.iddepartamento = idpais;
        this.nombre = nombre;
        this.pais = pais;
    }

    public UUID getIddepartamento() {
        return iddepartamento;
    }

    public String getNombre() {
        return nombre;
    }

    public PaisDomain getPais() {
        return pais;
    }
    public static DepartamentoDomain crear(String nombre, PaisDomain pais) {
        return new DepartamentoDomain(null, nombre, pais);
    }


    public static DepartamentoDomain reconstruir(UUID idpais, String nombre, PaisDomain pais) {
        return new DepartamentoDomain(idpais, nombre, pais);
    }

}
