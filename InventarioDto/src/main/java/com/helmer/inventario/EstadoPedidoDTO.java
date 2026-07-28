package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class EstadoPedidoDTO {

    private UUID idestadopedido;

    @NotBlank(message = "El nombre del estado es obligatorio")
    private String nombre;

    public UUID getIdestadopedido() {
        return idestadopedido;
    }

    public void setIdestadopedido(UUID idestadopedido) {
        this.idestadopedido = idestadopedido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final EstadoPedidoDTO dto = new EstadoPedidoDTO();

        private Builder() {
        }

        public Builder idestadopedido(UUID idestadopedido) {
            dto.setIdestadopedido(idestadopedido);
            return this;
        }

        public Builder nombre(String nombre) {
            dto.setNombre(nombre);
            return this;
        }

        public EstadoPedidoDTO build() {
            return dto;
        }
    }
}
