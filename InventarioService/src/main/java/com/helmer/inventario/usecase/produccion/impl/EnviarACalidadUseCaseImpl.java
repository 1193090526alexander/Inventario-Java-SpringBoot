package com.helmer.inventario.usecase.produccion.impl;

import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.produccion.EnviarACalidadUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * "Enviar a calidad" no es un estado más de la producción (queda en
 * TERMINADA): es solo la notificación de que el lote terminado ya pasó a
 * revisión de calidad, con su propia fecha para trazabilidad.
 */
@Service
public class EnviarACalidadUseCaseImpl implements EnviarACalidadUseCase {

    private static final String ESTADO_TERMINADA = "TERMINADA";

    private static final Logger LOGGER = LoggerFactory.getLogger(EnviarACalidadUseCaseImpl.class);

    private final ProduccionRepository produccionRepository;

    public EnviarACalidadUseCaseImpl(ProduccionRepository produccionRepository) {
        this.produccionRepository = produccionRepository;
    }

    @Override
    @Transactional
    public String execute(String idop) {
        try {
            if (idop == null || idop.isBlank()) {
                throw ServiceCustomException.createBusinessException(
                        "El id de la producción llegó nulo al enviar a calidad",
                        "Debe indicar la producción a enviar a calidad"
                );
            }

            ProduccionEntity produccionEntity = produccionRepository.findById(idop)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una producción con id: " + idop,
                            "La producción indicada no existe"
                    ));

            if (!ESTADO_TERMINADA.equalsIgnoreCase(produccionEntity.getEstadoProduccion().getNombre())) {
                throw ServiceCustomException.createBusinessException(
                        "La producción " + idop + " no está TERMINADA (estado actual: " + produccionEntity.getEstadoProduccion().getNombre() + ")",
                        "Solo se puede enviar a calidad una producción ya terminada"
                );
            }
            if (produccionEntity.isEnviadoacalidad()) {
                throw ServiceCustomException.createBusinessException(
                        "La producción " + idop + " ya fue enviada a calidad",
                        "Esta producción ya fue enviada a calidad"
                );
            }

            produccionEntity.setEnviadoacalidad(true);
            produccionEntity.setFechaenviocalidad(new Date());
            produccionRepository.save(produccionEntity);

            return "Producción enviada a calidad exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio enviando a calidad la producción {}", idop, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró enviar a calidad la producción. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado enviando a calidad la producción {}", idop, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró enviar a calidad la producción. Por favor intente nuevamente");
        }
    }
}
