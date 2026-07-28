package com.helmer.inventario.domain;

import java.util.UUID;

public class TipoCultivoDomain {
    private UUID idtipocultivo;
    private String tipo;

    public TipoCultivoDomain(UUID idtipocultivo, String tipo) {
        this.idtipocultivo = idtipocultivo;
        this.tipo = tipo;
    }

    public UUID getIdtipocultivo() {
        return idtipocultivo;
    }
    public String getTipo() {
        return tipo;
    }
    public static TipoCultivoDomain crear(String nombre) {
        return new TipoCultivoDomain(null, nombre);
    }
    public static TipoCultivoDomain reconstruir(UUID idtipocultivo, String nombre) {
        return new TipoCultivoDomain(idtipocultivo, nombre);
    }
}
