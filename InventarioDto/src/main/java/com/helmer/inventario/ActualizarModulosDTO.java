package com.helmer.inventario;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class ActualizarModulosDTO {

    @NotEmpty(message = "Debe habilitar al menos un módulo")
    private List<String> modulos;

    public List<String> getModulos() {
        return modulos;
    }

    public void setModulos(List<String> modulos) {
        this.modulos = modulos;
    }
}
