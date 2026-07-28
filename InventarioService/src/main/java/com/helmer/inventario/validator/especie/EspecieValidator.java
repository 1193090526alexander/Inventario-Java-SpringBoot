package com.helmer.inventario.validator.especie;

import com.helmer.inventario.EspecieRepository;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class EspecieValidator {

    private static final int LONGITUD_MINIMA_NOMBRE = 2;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;

    private final EspecieRepository especieRepository;

    public EspecieValidator(EspecieRepository especieRepository) {
        this.especieRepository = especieRepository;
    }

    public void validarCrear(EspecieDomain domain) {
        validarDominio(domain);
        validarNombre(domain.getNombre());
        validarNombreUnico(domain.getNombre());
    }

    private void validarDominio(EspecieDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de especie llegó nulo",
                    "Los datos de la especie son obligatorios"
            );
        }
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la especie llegó vacío o nulo",
                    "El nombre de la especie es obligatorio"
            );
        }
        if (nombre.trim().length() < LONGITUD_MINIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la especie es demasiado corto",
                    "El nombre de la especie debe tener al menos " + LONGITUD_MINIMA_NOMBRE + " caracteres"
            );
        }
        if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la especie supera los " + LONGITUD_MAXIMA_NOMBRE + " caracteres",
                    "El nombre de la especie debe contener máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarNombreUnico(String nombre) {
        if (especieRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe una especie registrada con el nombre: " + nombre,
                    "Ya existe una especie registrada con ese nombre"
            );
        }
    }
}
