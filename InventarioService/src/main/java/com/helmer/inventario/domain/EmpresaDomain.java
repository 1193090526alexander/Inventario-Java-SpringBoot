package com.helmer.inventario.domain;

import java.util.List;
import java.util.UUID;

public class EmpresaDomain {
    private final UUID idempresa;
    private final String nombre;
    private final boolean activo;
    private final List<String> modulos;

    public EmpresaDomain(UUID idempresa, String nombre, boolean activo, List<String> modulos) {
        this.idempresa = idempresa;
        this.nombre = nombre;
        this.activo = activo;
        this.modulos = modulos;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<String> getModulos() {
        return modulos;
    }
}
