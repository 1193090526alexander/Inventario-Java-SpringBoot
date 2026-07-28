package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;


public class TipoCultivoDTO {

    private UUID idtipocultivo;

    @NotBlank(message = "El tipo de cultivo es obligatorio")
    private String tipo;

    public UUID getIdtipocultivo() {
        return idtipocultivo;
    }

    public void setIdtipocultivo(UUID idtipocultivo) {
        this.idtipocultivo = idtipocultivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
