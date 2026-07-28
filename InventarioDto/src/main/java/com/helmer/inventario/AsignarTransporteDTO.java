package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class AsignarTransporteDTO {

    @NotNull(message = "Debe seleccionar la empresa transportadora")
    private UUID idempresatransportadora;

    @NotNull(message = "Debe seleccionar la sede de la transportadora")
    private UUID idsedetransportadora;

    private String domiciliarionombre;

    @NotBlank(message = "La guía de envío es obligatoria")
    private String guiaenvio;

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public void setIdempresatransportadora(UUID idempresatransportadora) {
        this.idempresatransportadora = idempresatransportadora;
    }

    public UUID getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public void setIdsedetransportadora(UUID idsedetransportadora) {
        this.idsedetransportadora = idsedetransportadora;
    }

    public String getDomiciliarionombre() {
        return domiciliarionombre;
    }

    public void setDomiciliarionombre(String domiciliarionombre) {
        this.domiciliarionombre = domiciliarionombre;
    }

    public String getGuiaenvio() {
        return guiaenvio;
    }

    public void setGuiaenvio(String guiaenvio) {
        this.guiaenvio = guiaenvio;
    }
}
