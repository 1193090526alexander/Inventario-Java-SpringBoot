package com.helmer.inventario.validator.estadoprocesoproduccion;

import com.helmer.inventario.EstadoProcesoProduccionRepository;
import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class EstadoProcesoProduccionValidator {

    private static final int LONGITUD_MAXIMA_CONVENCION = 10;

    private final EstadoProcesoProduccionRepository estadoProcesoProduccionRepository;

    public EstadoProcesoProduccionValidator(EstadoProcesoProduccionRepository estadoProcesoProduccionRepository) {
        this.estadoProcesoProduccionRepository = estadoProcesoProduccionRepository;
    }

    public void validarCrear(EstadoProcesoProduccionDomain domain) {
        validarDominio(domain);
        validarConvencion(domain.getConvencion());
        validarSignificado(domain.getSignificado());
        validarConvencionUnica(domain.getConvencion());
    }

    private void validarDominio(EstadoProcesoProduccionDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de estado de proceso de producción llegó nulo",
                    "Los datos de la fase de proceso son obligatorios"
            );
        }
    }

    private void validarConvencion(String convencion) {
        if (convencion == null || convencion.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La convención llegó vacía o nula",
                    "La convención es obligatoria"
            );
        }
        if (convencion.trim().length() > LONGITUD_MAXIMA_CONVENCION) {
            throw ServiceCustomException.createBusinessException(
                    "La convención supera los " + LONGITUD_MAXIMA_CONVENCION + " caracteres",
                    "La convención debe contener máximo " + LONGITUD_MAXIMA_CONVENCION + " caracteres"
            );
        }
    }

    private void validarSignificado(String significado) {
        if (significado == null || significado.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El significado llegó vacío o nulo",
                    "El significado es obligatorio"
            );
        }
    }

    private void validarConvencionUnica(String convencion) {
        if (estadoProcesoProduccionRepository.existsByConvencionIgnoreCase(convencion.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe una fase de proceso con la convención: " + convencion,
                    "Ya existe una fase de proceso registrada con esa convención"
            );
        }
    }
}
