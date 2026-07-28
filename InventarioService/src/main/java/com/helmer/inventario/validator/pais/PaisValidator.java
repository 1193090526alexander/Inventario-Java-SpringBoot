package com.helmer.inventario.validator.pais;

import com.helmer.exception.BusinessException;
import com.helmer.inventario.PaisRepository;
import com.helmer.inventario.domain.PaisDomain;
import org.springframework.stereotype.Component;

@Component
public class PaisValidator {

    private final PaisRepository paisRepository;

    public PaisValidator(PaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    public void validarCreasr(PaisDomain domain) {
        validarDominio(domain);
        validarNombreObligatorio(domain.getNombre());
        validarSoloLetrasYEspacios(domain.getNombre());
        validarLongitudNombre(domain.getNombre());
        validarPaisNoExiste(domain.getNombre());
    }

    private void validarDominio(PaisDomain domain) {
        if(domain == null) {
            throw new IllegalArgumentException("El domain es obligatorio");
        }
    }

    private void validarNombreObligatorio(String nombre) {
        if(nombre == null) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
    }
    private void validarLongitudNombre(String nombre) {
        if (nombre.trim().length()<3 ){
            throw new IllegalArgumentException("El nombre del pais debe tener al menos 3 caratceres");
        }
    }
    private void validarSoloLetrasYEspacios(String nombre) {
        if (!nombre.matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$")){
            throw new IllegalArgumentException("El nombre del pais solo puede contener letras y espacios");
        }
    }
    private void validarPaisNoExiste(String nombre) throws BusinessException {
        if (paisRepository.existsByNombreIgnoreCase(nombre.trim())){
            throw new BusinessException("Ya existe un país registrado con ese nombre");
        }
    }
}
