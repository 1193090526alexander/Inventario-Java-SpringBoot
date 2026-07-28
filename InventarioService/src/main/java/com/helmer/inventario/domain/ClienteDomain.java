package com.helmer.inventario.domain;

import com.helmer.inventario.service.ServiceCustomException;

import java.util.Date;
import java.util.UUID;

public class ClienteDomain {

    private final UUID idcliente;
    private String finca;
    private String nit;
    private String contacto;
    private String email;
    private String representantelegal;
    private String correorepresentantelegal;
    private String documentorepresentante;
    private MunicipioDomain municipio;
    private String direccion;
    private Date fechainiciocontrato;
    private Date fechainicioproduccion;
    private TipoCultivoDomain tipoCultivo;
    private boolean contratovigente;
    private boolean estado;
    private boolean bloqueo_cartera;

    private ClienteDomain(
            UUID idcliente,
            String finca,
            String nit,
            String contacto,
            String email,
            String representantelegal,
            String correorepresentantelegal,
            String documentorepresentante,
            MunicipioDomain municipio,
            String direccion,
            Date fechainiciocontrato,
            Date fechainicioproduccion,
            TipoCultivoDomain tipoCultivo,
            boolean contratovigente,
            boolean estado,
            boolean bloqueo_cartera
    ) {
        this.idcliente = idcliente;
        this.finca = finca;
        this.nit = nit;
        this.contacto = contacto;
        this.email = email;
        this.representantelegal = representantelegal;
        this.correorepresentantelegal = correorepresentantelegal;
        this.documentorepresentante = documentorepresentante;
        this.municipio = municipio;
        this.direccion = direccion;
        this.fechainiciocontrato = fechainiciocontrato;
        this.fechainicioproduccion = fechainicioproduccion;
        this.tipoCultivo = tipoCultivo;
        this.contratovigente = contratovigente;
        this.estado = estado;
        this.bloqueo_cartera = bloqueo_cartera;
    }

    /**
     * Un cliente nuevo siempre nace activo y sin bloqueo de cartera; estos dos
     * indicadores no son datos que el cliente de la API pueda fijar al registrar.
     */
    public static ClienteDomain crear(
            String finca,
            String nit,
            String contacto,
            String email,
            String representantelegal,
            String correorepresentantelegal,
            String documentorepresentante,
            MunicipioDomain municipio,
            String direccion,
            Date fechainiciocontrato,
            Date fechainicioproduccion,
            TipoCultivoDomain tipoCultivo,
            boolean contratovigente
    ) {
        return new ClienteDomain(
                null,
                finca,
                nit,
                contacto,
                email,
                representantelegal,
                correorepresentantelegal,
                documentorepresentante,
                municipio,
                direccion,
                fechainiciocontrato,
                fechainicioproduccion,
                tipoCultivo,
                contratovigente,
                true,
                false
        );
    }

    public static ClienteDomain reconstruir(
            UUID idcliente,
            String finca,
            String nit,
            String contacto,
            String email,
            String representantelegal,
            String correorepresentantelegal,
            String documentorepresentante,
            MunicipioDomain municipio,
            String direccion,
            Date fechainiciocontrato,
            Date fechainicioproduccion,
            TipoCultivoDomain tipoCultivo,
            boolean contratovigente,
            boolean estado,
            boolean bloqueo_cartera
    ) {
        return new ClienteDomain(
                idcliente,
                finca,
                nit,
                contacto,
                email,
                representantelegal,
                correorepresentantelegal,
                documentorepresentante,
                municipio,
                direccion,
                fechainiciocontrato,
                fechainicioproduccion,
                tipoCultivo,
                contratovigente,
                estado,
                bloqueo_cartera
        );
    }

    public void actualizarInformacion(
            String finca,
            String nit,
            String contacto,
            String email,
            String representantelegal,
            String correorepresentantelegal,
            String documentorepresentante,
            MunicipioDomain municipio,
            String direccion,
            Date fechainiciocontrato,
            Date fechainicioproduccion,
            TipoCultivoDomain tipoCultivo,
            boolean contratovigente
    ) {
        this.finca = finca;
        this.nit = nit;
        this.contacto = contacto;
        this.email = email;
        this.representantelegal = representantelegal;
        this.correorepresentantelegal = correorepresentantelegal;
        this.documentorepresentante = documentorepresentante;
        this.municipio = municipio;
        this.direccion = direccion;
        this.fechainiciocontrato = fechainiciocontrato;
        this.fechainicioproduccion = fechainicioproduccion;
        this.tipoCultivo = tipoCultivo;
        this.contratovigente = contratovigente;
    }

    public void activar() {
        if (this.estado) {
            throw ServiceCustomException.createBusinessException(
                    "El cliente " + idcliente + " ya se encuentra activo",
                    "El cliente ya se encuentra activo"
            );
        }
        this.estado = true;
    }

    public void inactivar() {
        if (!this.estado) {
            throw ServiceCustomException.createBusinessException(
                    "El cliente " + idcliente + " ya se encuentra inactivo",
                    "El cliente ya se encuentra inactivo"
            );
        }
        this.estado = false;
    }

    public void bloquearCartera() {
        if (this.bloqueo_cartera) {
            throw ServiceCustomException.createBusinessException(
                    "El cliente " + idcliente + " ya tiene la cartera bloqueada",
                    "El cliente ya tiene la cartera bloqueada"
            );
        }
        this.bloqueo_cartera = true;
    }

    public void desbloquearCartera() {
        if (!this.bloqueo_cartera) {
            throw ServiceCustomException.createBusinessException(
                    "El cliente " + idcliente + " no tiene bloqueo de cartera",
                    "El cliente no tiene bloqueo de cartera"
            );
        }
        this.bloqueo_cartera = false;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public String getFinca() {
        return finca;
    }

    public String getNit() {
        return nit;
    }

    public String getContacto() {
        return contacto;
    }

    public String getEmail() {
        return email;
    }

    public String getRepresentantelegal() {
        return representantelegal;
    }

    public String getCorreorepresentantelegal() {
        return correorepresentantelegal;
    }

    public String getDocumentorepresentante() {
        return documentorepresentante;
    }

    public MunicipioDomain getMunicipio() {
        return municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public Date getFechainiciocontrato() {
        return fechainiciocontrato;
    }

    public Date getFechainicioproduccion() {
        return fechainicioproduccion;
    }

    public TipoCultivoDomain getTipoCultivo() {
        return tipoCultivo;
    }

    public boolean isContratovigente() {
        return contratovigente;
    }

    public boolean isEstado() {
        return estado;
    }

    public boolean isBloqueo_cartera() {
        return bloqueo_cartera;
    }
}
