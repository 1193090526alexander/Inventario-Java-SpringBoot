package com.helmer.inventario.usecase.produccion.impl;

import com.helmer.inventario.EstadoProcesoProduccionEntity;
import com.helmer.inventario.EstadoProcesoProduccionRepository;
import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.EstadoProduccionRepository;
import com.helmer.inventario.MetodoProduccionEntity;
import com.helmer.inventario.MetodoProduccionRepository;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.domain.CambioEstadoProduccionComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.produccion.AvanzarEstadoProduccionUseCase;
import com.helmer.inventario.validator.demanda.DemandaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.Date;

/**
 * Al pasar a EN_PROCESO se elige la fase de proceso con la que arranca y se
 * calcula el lote (recién ahí arranca el proceso físico, antes no había
 * nada que numerar): L-{convención}-H{número de cepa}-{año}-{consecutivo}.
 * Al llegar a TERMINADA solo se guarda la fecha de vencimiento elegida: el
 * Kardex ya NO se genera automáticamente acá — ahora depende de que calidad
 * ACEPTE el lote (ver EvaluarCalidadUseCaseImpl), porque antes de eso no se
 * sabe si el lote es apto para convertirse en inventario disponible/reservado.
 */
@Service
public class AvanzarEstadoProduccionUseCaseImpl implements AvanzarEstadoProduccionUseCase {

    private static final String ESTADO_EN_PROCESO = "EN_PROCESO";
    private static final String ESTADO_TERMINADA = "TERMINADA";
    private static final String PREFIJO_LOTE = "L-";
    private static final int LONGITUD_CONSECUTIVO_LOTE = 4;

    private static final Logger LOGGER = LoggerFactory.getLogger(AvanzarEstadoProduccionUseCaseImpl.class);

    private final ProduccionRepository produccionRepository;
    private final EstadoProduccionRepository estadoProduccionRepository;
    private final EstadoProcesoProduccionRepository estadoProcesoProduccionRepository;
    private final MetodoProduccionRepository metodoProduccionRepository;
    private final DemandaValidator demandaValidator;

    public AvanzarEstadoProduccionUseCaseImpl(
            ProduccionRepository produccionRepository,
            EstadoProduccionRepository estadoProduccionRepository,
            EstadoProcesoProduccionRepository estadoProcesoProduccionRepository,
            MetodoProduccionRepository metodoProduccionRepository,
            DemandaValidator demandaValidator) {
        this.produccionRepository = produccionRepository;
        this.estadoProduccionRepository = estadoProduccionRepository;
        this.estadoProcesoProduccionRepository = estadoProcesoProduccionRepository;
        this.metodoProduccionRepository = metodoProduccionRepository;
        this.demandaValidator = demandaValidator;
    }

    @Override
    @Transactional
    public String execute(CambioEstadoProduccionComando comando) {
        try {
            demandaValidator.validarCambioEstado(comando);

            ProduccionEntity produccionEntity = produccionRepository.findById(comando.getIdop())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una producción con id: " + comando.getIdop(),
                            "La producción indicada no existe"
                    ));

            EstadoProduccionEntity nuevoEstado = estadoProduccionRepository.findByEmpresaIdempresaAndNombreIgnoreCase(produccionEntity.getEmpresa().getIdempresa(), comando.getNombreEstado())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un estado de producción llamado: " + comando.getNombreEstado(),
                            "El estado indicado no existe"
                    ));

            produccionEntity.setEstadoProduccion(nuevoEstado);

            if (ESTADO_EN_PROCESO.equalsIgnoreCase(comando.getNombreEstado()) && produccionEntity.getFechainicioproceso() == null) {
                EstadoProcesoProduccionEntity fase = estadoProcesoProduccionRepository.findById(comando.getIdestadoprocesoproduccion())
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe una fase de proceso con id: " + comando.getIdestadoprocesoproduccion(),
                                "La fase de proceso seleccionada no existe"
                        ));

                MetodoProduccionEntity metodo = metodoProduccionRepository.findById(comando.getIdmetodoproduccion())
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe un método de producción con id: " + comando.getIdmetodoproduccion(),
                                "El método de producción seleccionado no existe"
                        ));

                produccionEntity.setFechainicioproceso(new Date());
                produccionEntity.setEstadoProcesoProduccion(fase);
                produccionEntity.setMetodoProduccion(metodo);
                if (produccionEntity.getLote() == null) {
                    produccionEntity.setLote(generarSiguienteLote(fase.getConvencion(), produccionEntity.getCepa().getIdcepa()));
                }
            }

            if (ESTADO_TERMINADA.equalsIgnoreCase(comando.getNombreEstado())) {
                produccionEntity.setFechafinproceso(new Date());
                produccionEntity.setFechavencimiento(comando.getFechavencimiento());
            }

            produccionRepository.save(produccionEntity);

            return "Estado de la producción actualizado a " + nuevoEstado.getNombre();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio cambiando estado de la producción {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado de la producción. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando estado de la producción {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado de la producción. Por favor intente nuevamente");
        }
    }

    /**
     * Las cepas siempre nacen con id "IH" + consecutivo (ver
     * RegistrarCepaUseCaseImpl); "número de cepa" para el lote es esa misma
     * cadena sin la "I" (IH01 -> H01), no un número aparte.
     */
    private String generarSiguienteLote(String convencion, String idcepa) {
        String anio = String.format("%02d", Year.now().getValue() % 100);
        String numeroCepa = idcepa.startsWith("I") ? idcepa.substring(1) : idcepa;
        String prefijoCompleto = PREFIJO_LOTE + convencion + "-" + numeroCepa + "-" + anio + "-";

        int siguienteConsecutivo = produccionRepository.obtenerLotesConPrefijo(prefijoCompleto).stream()
                .mapToInt(lote -> Integer.parseInt(lote.substring(prefijoCompleto.length())))
                .max()
                .orElse(0) + 1;

        return prefijoCompleto + String.format("%0" + LONGITUD_CONSECUTIVO_LOTE + "d", siguienteConsecutivo);
    }
}
