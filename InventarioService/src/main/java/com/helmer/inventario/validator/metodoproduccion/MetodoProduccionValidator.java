package com.helmer.inventario.validator.metodoproduccion;

import com.helmer.inventario.MetodoProduccionRepository;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class MetodoProduccionValidator {

    private static final int LONGITUD_MINIMA_NOMBRE = 2;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;

    private final MetodoProduccionRepository metodoProduccionRepository;

    public MetodoProduccionValidator(MetodoProduccionRepository metodoProduccionRepository) {
        this.metodoProduccionRepository = metodoProduccionRepository;
    }

    public void validarCrear(MetodoProduccionDomain domain) {
        validarDominio(domain);
        validarNombre(domain.getNombre());
        validarNombreUnico(domain.getNombre());
    }

    private void validarDominio(MetodoProduccionDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de método de producción llegó nulo",
                    "Los datos del método de producción son obligatorios"
            );
        }
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del método de producción llegó vacío o nulo",
                    "El nombre del método de producción es obligatorio"
            );
        }
        if (nombre.trim().length() < LONGITUD_MINIMA_NOMBRE || nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del método de producción tiene una longitud inválida",
                    "El nombre del método de producción debe tener entre " + LONGITUD_MINIMA_NOMBRE + " y " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarNombreUnico(String nombre) {
        if (metodoProduccionRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe un método de producción registrado con el nombre: " + nombre,
                    "Ya existe un método de producción registrado con ese nombre"
            );
        }
    }
}
