package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.Date;

public class EvaluarCalidadDTO {

    @NotBlank(message = "El resultado es obligatorio")
    private String resultado;

    /** Solo obligatoria si la producción quedó sin fecha de vencimiento
     * (finalizada antes de esta actualización); si ya la tiene, se ignora. */
    private Date fechavencimiento;

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public void setFechavencimiento(Date fechavencimiento) {
        this.fechavencimiento = fechavencimiento;
    }
}
