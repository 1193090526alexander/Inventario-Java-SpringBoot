package com.helmer.inventario.domain;

import java.util.UUID;

public class MunicipioDomain {
    private UUID idmunicipio;
    private String nombre;
    private DepartamentoDomain departamento;

    public UUID getIdmunicipio() {
        return idmunicipio;
    }

    public String getNombre() {
        return nombre;
    }

    public DepartamentoDomain getDepartamento() {
        return departamento;
    }

    public MunicipioDomain(UUID idmunicipio, String nombre, DepartamentoDomain departamento) {
        this.idmunicipio = idmunicipio;
        this.nombre = nombre;
        this.departamento = departamento;
    }
    public static MunicipioDomain crear(String nombre, DepartamentoDomain departamento) {
        return new MunicipioDomain(null, nombre, departamento);
    }

    public static MunicipioDomain reconstruir(UUID idpais, String nombre, DepartamentoDomain departamento) {
        return new MunicipioDomain(idpais, nombre, departamento);
    }
}
