package com.helmer.inventario.validator.municipio;

import com.helmer.inventario.DepartamentoRepository;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class MunicipioValidator {

    private static final int LONGITUD_MAXIMA_NOMBRE = 50;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";

    private final DepartamentoRepository departamentoRepository;
    private final MunicipioRepository municipioRepository;

    public MunicipioValidator(DepartamentoRepository departamentoRepository, MunicipioRepository municipioRepository) {
        this.departamentoRepository = departamentoRepository;
        this.municipioRepository = municipioRepository;
    }

    public void validator(MunicipioDomain domain){
        validarDominio(domain);
        validarDepartamentoDominio(domain.getDepartamento());
        validarNombreObligatorio(domain.getNombre());
        validarNombreSinEspaciosVacios(domain.getNombre());
        validarSoloLetrasYEspacios(domain.getNombre());
        validarLongitudNombre(domain.getNombre());
        validarMunicipioNoExiste(domain.getNombre());
        validarNombreDepartamentoObligatorio(domain.getDepartamento().getNombre());
        validarDepartamentoExiste(domain.getDepartamento().getNombre());
    }

    private void validarDominio(MunicipioDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de municipio llegó nulo",
                    "Los datos del municipio son obligatorios"
            );
        }
    }

    private void validarDepartamentoDominio(DepartamentoDomain departamento) {
        if (departamento == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de departamento llegó nulo",
                    "Debe seleccionar un departamento para registrar el departamento"
            );
        }
    }

    private void validarNombreObligatorio(String nombre) {
        if (nombre == null) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del municipio llegó nulo",
                    "El nombre del municipio es obligatorio"
            );
        }
    }

    private void validarNombreSinEspaciosVacios(String nombre) {
        if (nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del municipio llegó vacío",
                    "El nombre del municipio no puede estar vacío"
            );
        }
    }

    private void validarSoloLetrasYEspacios(String nombre) {
        if (!nombre.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del municipio contiene caracteres inválidos: " + nombre,
                    "El nombre del municipio solo debe contener letras y espacios"
            );
        }
    }

    private void validarLongitudNombre(String nombre) {
        if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del municipio supera los 50 caracteres",
                    "El nombre del municipio debe contener máximo 50 caracteres"
            );
        }
    }

    private void validarMunicipioNoExiste(String nombre) {
        if (municipioRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe un municipio con el nombre: " + nombre,
                    "El municipio ya se encuentra registrado"
            );
        }
    }

    private void validarNombreDepartamentoObligatorio(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del departamento llegó vacío o nulo",
                    "El departamento es obligatorio"
            );
        }
    }

    private void validarDepartamentoExiste(String nombrePais) {
        if (!departamentoRepository.existsByNombreIgnoreCase(nombrePais.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un departamento con el nombre: " + nombrePais,
                    "El departamento seleccionado no existe"
            );
        }
    }

}
