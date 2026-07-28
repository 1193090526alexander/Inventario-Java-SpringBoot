package com.helmer.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class RegistrarProduccionDTO {

    @NotBlank(message = "Debe indicar la cepa a producir")
    private String idcepa;

    @NotEmpty(message = "Debe indicar al menos una línea a agrupar en la producción")
    @Valid
    private List<ItemProduccionDTO> items;

    @NotNull(message = "Debe seleccionar el profesional que ejecuta la producción")
    private UUID idprofesional;

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    public List<ItemProduccionDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemProduccionDTO> items) {
        this.items = items;
    }

    public UUID getIdprofesional() {
        return idprofesional;
    }

    public void setIdprofesional(UUID idprofesional) {
        this.idprofesional = idprofesional;
    }
}
