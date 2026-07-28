package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class RegistrarAnalisisCalidadDTO {

    @NotNull(message = "El tipo de análisis es obligatorio")
    private UUID idtipoanalisis;

    @NotNull(message = "Las esporas/ml son obligatorias")
    private Double esporasml;

    @NotNull(message = "Las UFC/ml son obligatorias")
    private Double ufcml;

    @NotBlank(message = "La dilución es obligatoria")
    @Size(max = 30, message = "La dilución debe tener máximo 30 caracteres")
    private String dilucion;

    @NotNull(message = "El número de colonias es obligatorio")
    private Integer ncolonias;

    @NotNull(message = "El número de colonias en dilución es obligatorio")
    private Integer ncoloniasdilucion;

    @NotNull(message = "La pureza es obligatoria")
    private Double pureza;

    @Size(max = 1000, message = "La observación debe tener máximo 1000 caracteres")
    private String observacion;

    public UUID getIdtipoanalisis() {
        return idtipoanalisis;
    }

    public void setIdtipoanalisis(UUID idtipoanalisis) {
        this.idtipoanalisis = idtipoanalisis;
    }

    public Double getEsporasml() {
        return esporasml;
    }

    public void setEsporasml(Double esporasml) {
        this.esporasml = esporasml;
    }

    public Double getUfcml() {
        return ufcml;
    }

    public void setUfcml(Double ufcml) {
        this.ufcml = ufcml;
    }

    public String getDilucion() {
        return dilucion;
    }

    public void setDilucion(String dilucion) {
        this.dilucion = dilucion;
    }

    public Integer getNcolonias() {
        return ncolonias;
    }

    public void setNcolonias(Integer ncolonias) {
        this.ncolonias = ncolonias;
    }

    public Integer getNcoloniasdilucion() {
        return ncoloniasdilucion;
    }

    public void setNcoloniasdilucion(Integer ncoloniasdilucion) {
        this.ncoloniasdilucion = ncoloniasdilucion;
    }

    public Double getPureza() {
        return pureza;
    }

    public void setPureza(Double pureza) {
        this.pureza = pureza;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
