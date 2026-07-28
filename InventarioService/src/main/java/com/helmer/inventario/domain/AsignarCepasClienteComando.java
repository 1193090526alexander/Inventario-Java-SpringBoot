package com.helmer.inventario.domain;

import java.util.List;
import java.util.UUID;

public class AsignarCepasClienteComando {

    private final UUID idcliente;
    private final List<String> idcepas;

    private AsignarCepasClienteComando(UUID idcliente, List<String> idcepas) {
        this.idcliente = idcliente;
        this.idcepas = idcepas;
    }

    public static AsignarCepasClienteComando de(UUID idcliente, List<String> idcepas) {
        return new AsignarCepasClienteComando(idcliente, idcepas);
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public List<String> getIdcepas() {
        return idcepas;
    }
}
