package com.helmer.inventario.usecase.cepa.impl;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.EspecieEntity;
import com.helmer.inventario.EspecieRepository;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.RegistrarCepaUseCase;
import com.helmer.inventario.validator.cepa.CepaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarCepaUseCaseImpl implements RegistrarCepaUseCase {

    private static final String PREFIJO_IDCEPA = "IH";
    private static final int LONGITUD_CONSECUTIVO = 2;

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarCepaUseCaseImpl.class);

    private final CepaRepository cepaRepository;
    private final EspecieRepository especieRepository;
    private final CepaValidator cepaValidator;
    private final CepaEntityMapper cepaEntityMapper;

    public RegistrarCepaUseCaseImpl(
            CepaRepository cepaRepository,
            EspecieRepository especieRepository,
            CepaValidator cepaValidator,
            CepaEntityMapper cepaEntityMapper) {
        this.cepaRepository = cepaRepository;
        this.especieRepository = especieRepository;
        this.cepaValidator = cepaValidator;
        this.cepaEntityMapper = cepaEntityMapper;
    }

    @Override
    @Transactional
    public String execute(CepaDomain domain, UUID idempresa) {
        try {
            cepaValidator.validarCrear(domain);

            EspecieEntity especieEntity = especieRepository.findById(domain.getEspecie().getIdespecie())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una especie con id: " + domain.getEspecie().getIdespecie(),
                            "La especie seleccionada no existe"
                    ));

            CepaEntity cepaEntity = cepaEntityMapper.toEntity(domain);
            cepaEntity.setIdempresa(idempresa);
            cepaEntity.setIdcepa(generarSiguienteIdCepa(idempresa));
            cepaEntity.setEspecie(especieEntity);

            cepaRepository.save(cepaEntity);

            return "Cepa registrada exitosamente con el id " + cepaEntity.getIdcepa();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando cepa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la cepa. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando cepa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la cepa. Por favor intente nuevamente");
        }
    }

    /**
     * idcepa no lo genera la base de datos: es un consecutivo propio de cada
     * empresa (IH01, IH02, ...), reiniciado en cada una — dos empresas
     * distintas pueden tener ambas una cepa "IH01" (ver CepaId). Se calcula
     * en Java a partir del máximo existente PARA ESA EMPRESA para que el
     * orden numérico no se rompa al pasar de 2 a 3 dígitos (algo que sí
     * pasaría si se comparara "IH100" contra "IH99" como texto).
     */
    private String generarSiguienteIdCepa(UUID idempresa) {
        int siguienteConsecutivo = cepaRepository.obtenerTodosLosIdsDeEmpresa(idempresa).stream()
                .mapToInt(this::extraerConsecutivo)
                .max()
                .orElse(0) + 1;
        return PREFIJO_IDCEPA + String.format("%0" + LONGITUD_CONSECUTIVO + "d", siguienteConsecutivo);
    }

    private int extraerConsecutivo(String idcepa) {
        return Integer.parseInt(idcepa.substring(PREFIJO_IDCEPA.length()));
    }
}
