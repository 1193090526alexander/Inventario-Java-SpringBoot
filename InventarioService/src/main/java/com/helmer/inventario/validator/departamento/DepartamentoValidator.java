package com.helmer.inventario.validator.departamento;

import com.helmer.inventario.DepartamentoRepository;
import com.helmer.inventario.PaisRepository;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class DepartamentoValidator {

    private static final int LONGITUD_MAXIMA_NOMBRE = 50;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";

    private final DepartamentoRepository departamentoRepository;
    private final PaisRepository paisRepository;

    public DepartamentoValidator(
            DepartamentoRepository departamentoRepository,
            PaisRepository paisRepository
    ) {
        this.departamentoRepository = departamentoRepository;
        this.paisRepository = paisRepository;
    }

    public void validate(DepartamentoDomain domain) {
        validarDominio(domain);
        validarPaisDominio(domain.getPais());
        validarNombreObligatorio(domain.getNombre());
        validarNombreSinEspaciosVacios(domain.getNombre());
        validarSoloLetrasYEspacios(domain.getNombre());
        validarLongitudNombre(domain.getNombre());
        validarDepartamentoNoExiste(domain.getNombre());
        validarNombrePaisObligatorio(domain.getPais().getNombre());
        validarPaisExiste(domain.getPais().getNombre());
    }

    private void validarDominio(DepartamentoDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de departamento llegó nulo",
                    "Los datos del departamento son obligatorios"
            );
        }
    }

    private void validarPaisDominio(PaisDomain pais) {
        if (pais == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de país llegó nulo",
                    "Debe seleccionar un país para registrar el departamento"
            );
        }
    }

    private void validarNombreObligatorio(String nombre) {
        if (nombre == null) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del departamento llegó nulo",
                    "El nombre del departamento es obligatorio"
            );
        }
    }

    private void validarNombreSinEspaciosVacios(String nombre) {
        if (nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del departamento llegó vacío",
                    "El nombre del departamento no puede estar vacío"
            );
        }
    }

    private void validarSoloLetrasYEspacios(String nombre) {
        if (!nombre.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del departamento contiene caracteres inválidos: " + nombre,
                    "El nombre del departamento solo debe contener letras y espacios"
            );
        }
    }

    private void validarLongitudNombre(String nombre) {
        if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del departamento supera los 50 caracteres",
                    "El nombre del departamento debe contener máximo 50 caracteres"
            );
        }
    }

    private void validarDepartamentoNoExiste(String nombre) {
        if (departamentoRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe un departamento con el nombre: " + nombre,
                    "El departamento ya se encuentra registrado"
            );
        }
    }

    private void validarNombrePaisObligatorio(String nombrePais) {
        if (nombrePais == null || nombrePais.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del país llegó vacío o nulo",
                    "El país es obligatorio"
            );
        }
    }

    private void validarPaisExiste(String nombrePais) {
        if (!paisRepository.existsByNombreIgnoreCase(nombrePais.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un país con el nombre: " + nombrePais,
                    "El país seleccionado no existe"
            );
        }
    }
}