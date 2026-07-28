package com.helmer.inventario.domain;

import java.util.UUID;

public class RegistrarAnalisisCalidadComando {

    private final String idop;
    private final UUID idtipoanalisis;
    private final Double esporasml;
    private final Double ufcml;
    private final String dilucion;
    private final Integer ncolonias;
    private final Integer ncoloniasdilucion;
    private final Double pureza;
    private final String observacion;
    private final String usuarioanalisis;

    private RegistrarAnalisisCalidadComando(
            String idop, UUID idtipoanalisis, Double esporasml, Double ufcml, String dilucion,
            Integer ncolonias, Integer ncoloniasdilucion, Double pureza, String observacion, String usuarioanalisis) {
        this.idop = idop;
        this.idtipoanalisis = idtipoanalisis;
        this.esporasml = esporasml;
        this.ufcml = ufcml;
        this.dilucion = dilucion;
        this.ncolonias = ncolonias;
        this.ncoloniasdilucion = ncoloniasdilucion;
        this.pureza = pureza;
        this.observacion = observacion;
        this.usuarioanalisis = usuarioanalisis;
    }

    public static RegistrarAnalisisCalidadComando de(
            String idop, UUID idtipoanalisis, Double esporasml, Double ufcml, String dilucion,
            Integer ncolonias, Integer ncoloniasdilucion, Double pureza, String observacion, String usuarioanalisis) {
        return new RegistrarAnalisisCalidadComando(
                idop, idtipoanalisis, esporasml, ufcml, dilucion, ncolonias, ncoloniasdilucion, pureza, observacion, usuarioanalisis);
    }

    public String getIdop() {
        return idop;
    }

    public UUID getIdtipoanalisis() {
        return idtipoanalisis;
    }

    public Double getEsporasml() {
        return esporasml;
    }

    public Double getUfcml() {
        return ufcml;
    }

    public String getDilucion() {
        return dilucion;
    }

    public Integer getNcolonias() {
        return ncolonias;
    }

    public Integer getNcoloniasdilucion() {
        return ncoloniasdilucion;
    }

    public Double getPureza() {
        return pureza;
    }

    public String getObservacion() {
        return observacion;
    }

    public String getUsuarioanalisis() {
        return usuarioanalisis;
    }
}
