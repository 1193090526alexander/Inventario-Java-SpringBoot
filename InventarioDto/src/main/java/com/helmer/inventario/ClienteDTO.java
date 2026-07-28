package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.UUID;

public class ClienteDTO {

    private UUID idcliente;

    @NotBlank(message = "El nombre de la finca es obligatorio")
    private String finca;

    @NotBlank(message = "El NIT es obligatorio")
    private String nit;

    @NotBlank(message = "El número de contacto es obligatorio")
    private String contacto;

    @NotBlank(message = "El email es obligatorio")
    private String email;

    @NotBlank(message = "El nombre del representante legal es obligatorio")
    private String representantelegal;

    @NotBlank(message = "El correo del representante legal es obligatorio")
    private String correorepresentantelegal;

    @NotBlank(message = "El documento del representante legal es obligatorio")
    private String documentorepresentante;

    @NotNull(message = "Debe seleccionar un municipio para el cliente")
    private MunicipioDTO municipio;

    @NotBlank(message = "La dirección es obligatoria")
    private String direccion;

    @NotNull(message = "La fecha de inicio de contrato es obligatoria")
    private Date fechainiciocontrato;

    private Date fechainicioproduccion;

    @NotNull(message = "Debe seleccionar un tipo de cultivo para el cliente")
    private TipoCultivoDTO tipoCultivo;

    private boolean contratovigente;
    private boolean estado;
    private boolean bloqueo_cartera;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public String getFinca() {
        return finca;
    }

    public void setFinca(String finca) {
        this.finca = finca;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getRepresentantelegal() {
        return representantelegal;
    }

    public void setRepresentantelegal(String representantelegal) {
        this.representantelegal = representantelegal;
    }

    public MunicipioDTO getMunicipio() {
        return municipio;
    }

    public void setMunicipio(MunicipioDTO municipio) {
        this.municipio = municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Date getFechainicioproduccion() {
        return fechainicioproduccion;
    }

    public void setFechainicioproduccion(Date fechainicioproduccion) {
        this.fechainicioproduccion = fechainicioproduccion;
    }

    public Date getFechainiciocontrato() {
        return fechainiciocontrato;
    }

    public void setFechainiciocontrato(Date fechainiciocontrato) {
        this.fechainiciocontrato = fechainiciocontrato;
    }

    public String getDocumentorepresentante() {
        return documentorepresentante;
    }

    public void setDocumentorepresentante(String documentorepresentante) {
        this.documentorepresentante = documentorepresentante;
    }

    public String getCorreorepresentantelegal() {
        return correorepresentantelegal;
    }

    public void setCorreorepresentantelegal(String correorepresentantelegal) {
        this.correorepresentantelegal = correorepresentantelegal;
    }

    public TipoCultivoDTO getTipoCultivo() {
        return tipoCultivo;
    }

    public void setTipoCultivo(TipoCultivoDTO tipoCultivo) {
        this.tipoCultivo = tipoCultivo;
    }

    public boolean isContratovigente() {
        return contratovigente;
    }

    public void setContratovigente(boolean contratovigente) {
        this.contratovigente = contratovigente;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public boolean isBloqueo_cartera() {
        return bloqueo_cartera;
    }

    public void setBloqueo_cartera(boolean bloqueo_cartera) {
        this.bloqueo_cartera = bloqueo_cartera;
    }
}
