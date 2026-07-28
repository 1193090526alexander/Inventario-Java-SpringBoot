package com.helmer.inventario.usecase.calidad.impl;

import com.helmer.inventario.CalidadEntity;
import com.helmer.inventario.CalidadRepository;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.TipoAnalisisEntity;
import com.helmer.inventario.TipoAnalisisRepository;
import com.helmer.inventario.domain.RegistrarAnalisisCalidadComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.calidad.RegistrarAnalisisCalidadUseCase;
import com.helmer.inventario.validator.calidad.CalidadValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * Registra un análisis de calidad para el lote de una producción TERMINADA
 * que ya fue enviada a calidad. Todavía no decide nada: queda "pendiente"
 * (resultado nulo) hasta que se evalúe (ver EvaluarCalidadUseCaseImpl).
 */
@Service
public class RegistrarAnalisisCalidadUseCaseImpl implements RegistrarAnalisisCalidadUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarAnalisisCalidadUseCaseImpl.class);

    private final ProduccionRepository produccionRepository;
    private final TipoAnalisisRepository tipoAnalisisRepository;
    private final CalidadRepository calidadRepository;
    private final CalidadValidator calidadValidator;

    public RegistrarAnalisisCalidadUseCaseImpl(
            ProduccionRepository produccionRepository,
            TipoAnalisisRepository tipoAnalisisRepository,
            CalidadRepository calidadRepository,
            CalidadValidator calidadValidator) {
        this.produccionRepository = produccionRepository;
        this.tipoAnalisisRepository = tipoAnalisisRepository;
        this.calidadRepository = calidadRepository;
        this.calidadValidator = calidadValidator;
    }

    @Override
    @Transactional
    public String execute(RegistrarAnalisisCalidadComando comando) {
        try {
            ProduccionEntity produccion = produccionRepository.findById(comando.getIdop())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una producción con id: " + comando.getIdop(),
                            "La producción indicada no existe"
                    ));

            calidadValidator.validarRegistrarAnalisis(produccion, comando);

            TipoAnalisisEntity tipoAnalisis = tipoAnalisisRepository.findById(comando.getIdtipoanalisis())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un tipo de análisis con id: " + comando.getIdtipoanalisis(),
                            "El tipo de análisis seleccionado no existe"
                    ));

            CalidadEntity calidad = new CalidadEntity();
            calidad.setProduccion(produccion);
            calidad.setEmpresa(produccion.getEmpresa());
            calidad.setLote(produccion.getLote());
            calidad.setTipoAnalisis(tipoAnalisis);
            calidad.setEsporasml(comando.getEsporasml());
            calidad.setUfcml(comando.getUfcml());
            calidad.setDilucion(comando.getDilucion());
            calidad.setNcolonias(comando.getNcolonias());
            calidad.setNcoloniasdilucion(comando.getNcoloniasdilucion());
            calidad.setPureza(comando.getPureza());
            calidad.setObservacion(comando.getObservacion());
            calidad.setUsuarioanalisis(comando.getUsuarioanalisis());
            calidad.setFecharegistro(new Date());
            calidadRepository.save(calidad);

            return "Análisis de calidad registrado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando análisis de calidad para {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el análisis de calidad. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando análisis de calidad para {}", comando != null ? comando.getIdop() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el análisis de calidad. Por favor intente nuevamente");
        }
    }
}
