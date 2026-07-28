package com.helmer.inventario.validator.cepa;

import com.helmer.inventario.EspecieRepository;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class CepaValidator {

    private static final int LONGITUD_MAXIMA_BLANCO_BIOLOGICO = 150;

    private final EspecieRepository especieRepository;

    public CepaValidator(EspecieRepository especieRepository) {
        this.especieRepository = especieRepository;
    }

    public void validarCrear(CepaDomain domain) {
        validarDominio(domain);
        validarEspecie(domain.getEspecie());
        validarBlancoBiologico(domain.getBlancobiologico());
    }

    private void validarDominio(CepaDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de cepa llegó nulo",
                    "Los datos de la cepa son obligatorios"
            );
        }
    }

    private void validarEspecie(EspecieDomain especie) {
        if (especie == null || especie.getIdespecie() == null) {
            throw ServiceCustomException.createBusinessException(
                    "La especie de la cepa llegó nula",
                    "Debe seleccionar una especie para la cepa"
            );
        }
        if (!especieRepository.existsById(especie.getIdespecie())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe una especie con id: " + especie.getIdespecie(),
                    "La especie seleccionada no existe"
            );
        }
    }

    private void validarBlancoBiologico(String blancobiologico) {
        if (blancobiologico == null || blancobiologico.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El blanco biológico de la cepa llegó vacío o nulo",
                    "El blanco biológico es obligatorio"
            );
        }
        if (blancobiologico.trim().length() > LONGITUD_MAXIMA_BLANCO_BIOLOGICO) {
            throw ServiceCustomException.createBusinessException(
                    "El blanco biológico supera los " + LONGITUD_MAXIMA_BLANCO_BIOLOGICO + " caracteres",
                    "El blanco biológico debe contener máximo " + LONGITUD_MAXIMA_BLANCO_BIOLOGICO + " caracteres"
            );
        }
    }
}
