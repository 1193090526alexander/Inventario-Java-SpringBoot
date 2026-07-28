package com.helmer.inventario.domain;

import com.helmer.inventario.TipoKardex;

import java.util.Date;
import java.util.UUID;

/**
 * idpedido/idcliente no se guardan en la fila de Kardex: se derivan de
 * {@code iddetalle} (línea de pedido) al mapear desde la entidad, y quedan
 * nulos cuando el kardex todavía no está reservado a ningún pedido.
 */
public class KardexDomain {

    private final UUID idkardex;
    private final String lote;
    private final String idop;
    private final CepaDomain cepa;
    private final UUID iddetalle;
    private final String idpedido;
    private final UUID idcliente;
    private final Integer cantidad;
    private final TipoKardex tipoKardex;
    private final Date fechavencimiento;
    private final Date fechamaximadespacho;

    private KardexDomain(Builder builder) {
        this.idkardex = builder.idkardex;
        this.lote = builder.lote;
        this.idop = builder.idop;
        this.cepa = builder.cepa;
        this.iddetalle = builder.iddetalle;
        this.idpedido = builder.idpedido;
        this.idcliente = builder.idcliente;
        this.cantidad = builder.cantidad;
        this.tipoKardex = builder.tipoKardex;
        this.fechavencimiento = builder.fechavencimiento;
        this.fechamaximadespacho = builder.fechamaximadespacho;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public String getLote() {
        return lote;
    }

    public String getIdop() {
        return idop;
    }

    public CepaDomain getCepa() {
        return cepa;
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public TipoKardex getTipoKardex() {
        return tipoKardex;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public Date getFechamaximadespacho() {
        return fechamaximadespacho;
    }

    public static class Builder {
        private UUID idkardex;
        private String lote;
        private String idop;
        private CepaDomain cepa;
        private UUID iddetalle;
        private String idpedido;
        private UUID idcliente;
        private Integer cantidad;
        private TipoKardex tipoKardex;
        private Date fechavencimiento;
        private Date fechamaximadespacho;

        private Builder() {
        }

        public Builder idkardex(UUID idkardex) {
            this.idkardex = idkardex;
            return this;
        }

        public Builder lote(String lote) {
            this.lote = lote;
            return this;
        }

        public Builder idop(String idop) {
            this.idop = idop;
            return this;
        }

        public Builder cepa(CepaDomain cepa) {
            this.cepa = cepa;
            return this;
        }

        public Builder iddetalle(UUID iddetalle) {
            this.iddetalle = iddetalle;
            return this;
        }

        public Builder idpedido(String idpedido) {
            this.idpedido = idpedido;
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public Builder cantidad(Integer cantidad) {
            this.cantidad = cantidad;
            return this;
        }

        public Builder tipoKardex(TipoKardex tipoKardex) {
            this.tipoKardex = tipoKardex;
            return this;
        }

        public Builder fechavencimiento(Date fechavencimiento) {
            this.fechavencimiento = fechavencimiento;
            return this;
        }

        public Builder fechamaximadespacho(Date fechamaximadespacho) {
            this.fechamaximadespacho = fechamaximadespacho;
            return this;
        }

        public KardexDomain build() {
            return new KardexDomain(this);
        }
    }
}
