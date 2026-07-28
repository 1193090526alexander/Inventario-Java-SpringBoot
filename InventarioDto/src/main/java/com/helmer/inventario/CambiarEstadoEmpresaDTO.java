package com.helmer.inventario;

import jakarta.validation.constraints.NotNull;

public class CambiarEstadoEmpresaDTO {

    @NotNull(message = "Debe indicar el nuevo estado de la empresa")
    private Boolean activo;

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
