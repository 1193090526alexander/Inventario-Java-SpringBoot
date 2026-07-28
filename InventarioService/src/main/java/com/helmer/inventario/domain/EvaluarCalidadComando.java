package com.helmer.inventario.domain;

import java.util.Date;

public class EvaluarCalidadComando {

    private final String idop;
    private final String resultado;
    /** Solo se usa si la producción se finalizó antes de que existiera esta
     * columna y quedó sin fecha de vencimiento: permite completarla recién
     * al aceptar, en vez de bloquear el lote sin forma de arreglarlo. */
    private final Date fechavencimiento;

    private EvaluarCalidadComando(String idop, String resultado, Date fechavencimiento) {
        this.idop = idop;
        this.resultado = resultado;
        this.fechavencimiento = fechavencimiento;
    }

    public static EvaluarCalidadComando de(String idop, String resultado, Date fechavencimiento) {
        return new EvaluarCalidadComando(idop, resultado, fechavencimiento);
    }

    public String getIdop() {
        return idop;
    }

    public String getResultado() {
        return resultado;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }
}
