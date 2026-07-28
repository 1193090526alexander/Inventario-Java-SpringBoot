package com.helmer.inventario;

import java.util.List;
import java.util.UUID;

public class EmpresaDTO {

    private UUID idempresa;
    private String nombre;
    private boolean activo;
    private List<String> modulos;

    public EmpresaDTO() {
    }

    public EmpresaDTO(UUID idempresa, String nombre, boolean activo, List<String> modulos) {
        this.idempresa = idempresa;
        this.nombre = nombre;
        this.activo = activo;
        this.modulos = modulos;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(UUID idempresa) {
        this.idempresa = idempresa;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<String> getModulos() {
        return modulos;
    }

    public void setModulos(List<String> modulos) {
        this.modulos = modulos;
    }
}
