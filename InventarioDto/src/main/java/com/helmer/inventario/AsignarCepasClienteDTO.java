package com.helmer.inventario;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public class AsignarCepasClienteDTO {

    // Sin @NotNull: siempre se sobrescribe con el {idcliente} de la URL
    // (ver AsignarCepasClienteController), así el cliente nunca puede asignar
    // cepas a nombre de otra finca.
    private UUID idcliente;

    @NotEmpty(message = "Debe indicar al menos una cepa para asignar")
    private List<String> idcepas;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public List<String> getIdcepas() {
        return idcepas;
    }

    public void setIdcepas(List<String> idcepas) {
        this.idcepas = idcepas;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final AsignarCepasClienteDTO dto = new AsignarCepasClienteDTO();

        private Builder() {
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public Builder idcepas(List<String> idcepas) {
            dto.setIdcepas(idcepas);
            return this;
        }

        public AsignarCepasClienteDTO build() {
            return dto;
        }
    }
}
