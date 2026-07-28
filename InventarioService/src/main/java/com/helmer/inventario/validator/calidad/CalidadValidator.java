package com.helmer.inventario.validator.calidad;

import com.helmer.inventario.CalidadRepository;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ResultadoCalidad;
import com.helmer.inventario.domain.RegistrarAnalisisCalidadComando;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class CalidadValidator {

    private static final String ESTADO_TERMINADA = "TERMINADA";

    private final CalidadRepository calidadRepository;

    public CalidadValidator(CalidadRepository calidadRepository) {
        this.calidadRepository = calidadRepository;
    }

    public void validarRegistrarAnalisis(ProduccionEntity produccion, RegistrarAnalisisCalidadComando comando) {
        if (!ESTADO_TERMINADA.equalsIgnoreCase(produccion.getEstadoProduccion().getNombre())) {
            throw ServiceCustomException.createBusinessException(
                    "La producción " + produccion.getIdop() + " no está TERMINADA",
                    "Solo se puede registrar un análisis cuando la producción está terminada"
            );
        }
        if (!produccion.isEnviadoacalidad()) {
            throw ServiceCustomException.createBusinessException(
                    "La producción " + produccion.getIdop() + " no se ha enviado a calidad",
                    "Primero debe enviar la producción a calidad"
            );
        }
        if (calidadRepository.findByProduccionIdopAndResultadoIsNull(produccion.getIdop()).isPresent()) {
            throw ServiceCustomException.createBusinessException(
                    "Ya hay un análisis pendiente de evaluar para la producción " + produccion.getIdop(),
                    "Ya hay un análisis pendiente de evaluar; evalúelo antes de registrar uno nuevo"
            );
        }
        if (comando.getIdtipoanalisis() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El tipo de análisis llegó nulo",
                    "Debe seleccionar el tipo de análisis"
            );
        }
    }

    public ResultadoCalidad validarEvaluar(String resultado) {
        if (resultado == null || resultado.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El resultado llegó vacío o nulo",
                    "Debe indicar si el lote se acepta o se rechaza"
            );
        }
        try {
            return ResultadoCalidad.valueOf(resultado.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw ServiceCustomException.createBusinessException(
                    "Resultado de calidad inválido: " + resultado,
                    "El resultado debe ser ACEPTADA o RECHAZADA"
            );
        }
    }
}
