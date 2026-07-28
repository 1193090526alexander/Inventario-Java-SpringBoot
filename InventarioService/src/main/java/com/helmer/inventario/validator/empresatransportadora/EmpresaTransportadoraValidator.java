package com.helmer.inventario.validator.empresatransportadora;

import com.helmer.inventario.EmpresaTransportadoraRepository;
import com.helmer.inventario.domain.EmpresaTransportadoraDomain;
import com.helmer.inventario.domain.SedeTransportadoraDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EmpresaTransportadoraValidator {

    private final EmpresaTransportadoraRepository empresaTransportadoraRepository;

    public EmpresaTransportadoraValidator(EmpresaTransportadoraRepository empresaTransportadoraRepository) {
        this.empresaTransportadoraRepository = empresaTransportadoraRepository;
    }

    public void validarCrear(EmpresaTransportadoraDomain domain, UUID idempresa) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de empresa transportadora llegó nulo",
                    "Los datos de la transportadora son obligatorios"
            );
        }
        if (domain.getNombre() == null || domain.getNombre().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la transportadora llegó vacío o nulo",
                    "El nombre de la transportadora es obligatorio"
            );
        }
        if (domain.getNit() == null || domain.getNit().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El NIT de la transportadora llegó vacío o nulo",
                    "El NIT es obligatorio"
            );
        }
        if (empresaTransportadoraRepository.existsByEmpresaIdempresaAndNit(idempresa, domain.getNit().trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe una transportadora con NIT: " + domain.getNit(),
                    "Ya existe una transportadora registrada con ese NIT"
            );
        }
        if (domain.getTelefono() == null || domain.getTelefono().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El teléfono de la transportadora llegó vacío o nulo",
                    "El teléfono es obligatorio"
            );
        }
    }

    public void validarCrearSede(SedeTransportadoraDomain domain) {
        if (domain == null || domain.getIdempresatransportadora() == null) {
            throw ServiceCustomException.createBusinessException(
                    "La sede transportadora llegó sin empresa transportadora asociada",
                    "Debe indicar a qué transportadora pertenece esta sede"
            );
        }
        if (domain.getNombresede() == null || domain.getNombresede().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la sede transportadora llegó vacío o nulo",
                    "El nombre de la sede es obligatorio"
            );
        }
        if (domain.getDireccion() == null || domain.getDireccion().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "La dirección de la sede transportadora llegó vacía o nula",
                    "La dirección es obligatoria"
            );
        }
        if (domain.getMunicipio() == null || domain.getMunicipio().getIdmunicipio() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El municipio de la sede transportadora llegó vacío o nulo",
                    "Debe seleccionar el municipio de la sede"
            );
        }
    }
}
