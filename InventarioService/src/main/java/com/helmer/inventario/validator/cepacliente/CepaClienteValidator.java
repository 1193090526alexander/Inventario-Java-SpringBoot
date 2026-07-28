package com.helmer.inventario.validator.cepacliente;

import com.helmer.inventario.domain.AsignarCepasClienteComando;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class CepaClienteValidator {

    public void validarAsignar(AsignarCepasClienteComando comando) {
        if (comando == null) {
            throw ServiceCustomException.createBusinessException(
                    "El comando de asignación de cepas llegó nulo",
                    "Los datos de la asignación son obligatorios"
            );
        }
        if (comando.getIdcliente() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El id del cliente llegó nulo al asignar cepas",
                    "Debe indicar a qué cliente se le asignarán las cepas"
            );
        }
        if (comando.getIdcepas() == null || comando.getIdcepas().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La lista de cepas llegó vacía o nula al asignar cepas",
                    "Debe indicar al menos una cepa para asignar"
            );
        }
        for (String idcepa : comando.getIdcepas()) {
            if (idcepa == null || idcepa.isBlank()) {
                throw ServiceCustomException.createBusinessException(
                        "La lista de cepas contiene un id vacío o nulo",
                        "Uno de los ids de cepa indicados está vacío"
                );
            }
        }
    }
}
