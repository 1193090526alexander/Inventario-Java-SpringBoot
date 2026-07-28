package com.helmer.inventario.validator.tipoanalisis;

import com.helmer.inventario.TipoAnalisisRepository;
import com.helmer.inventario.domain.TipoAnalisisDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class TipoAnalisisValidator {

    private static final int LONGITUD_MAXIMA_NOMBRE = 150;

    private final TipoAnalisisRepository tipoAnalisisRepository;

    public TipoAnalisisValidator(TipoAnalisisRepository tipoAnalisisRepository) {
        this.tipoAnalisisRepository = tipoAnalisisRepository;
    }

    public void validarCrear(TipoAnalisisDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de tipo de análisis llegó nulo",
                    "Los datos del tipo de análisis son obligatorios"
            );
        }
        String nombre = domain.getNombre();
        if (nombre == null || nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre llegó vacío o nulo",
                    "El nombre es obligatorio"
            );
        }
        if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre supera los " + LONGITUD_MAXIMA_NOMBRE + " caracteres",
                    "El nombre debe contener máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
        if (tipoAnalisisRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe un tipo de análisis con el nombre: " + nombre,
                    "Ya existe un tipo de análisis registrado con ese nombre"
            );
        }
    }
}
