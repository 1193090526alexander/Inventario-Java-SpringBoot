package com.helmer.inventario.usecase.metodoproduccion.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.MetodoProduccionEntity;
import com.helmer.inventario.MetodoProduccionRepository;
import com.helmer.inventario.domain.MetodoProduccionDomain;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.metodoproduccion.RegistrarMetodoProduccionUseCase;
import com.helmer.inventario.validator.metodoproduccion.MetodoProduccionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarMetodoProduccionUseCaseImpl implements RegistrarMetodoProduccionUseCase {

    private static final String PREFIJO_ID = "L";

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarMetodoProduccionUseCaseImpl.class);

    private final MetodoProduccionRepository metodoProduccionRepository;
    private final EmpresaRepository empresaRepository;
    private final MetodoProduccionValidator metodoProduccionValidator;
    private final MetodoProduccionEntityMapper metodoProduccionEntityMapper;

    public RegistrarMetodoProduccionUseCaseImpl(
            MetodoProduccionRepository metodoProduccionRepository,
            EmpresaRepository empresaRepository,
            MetodoProduccionValidator metodoProduccionValidator,
            MetodoProduccionEntityMapper metodoProduccionEntityMapper) {
        this.metodoProduccionRepository = metodoProduccionRepository;
        this.empresaRepository = empresaRepository;
        this.metodoProduccionValidator = metodoProduccionValidator;
        this.metodoProduccionEntityMapper = metodoProduccionEntityMapper;
    }

    @Override
    @Transactional
    public String execute(MetodoProduccionDomain domain, UUID idempresa) {
        try {
            metodoProduccionValidator.validarCrear(domain);

            MetodoProduccionEntity entity = metodoProduccionEntityMapper.toEntity(domain);
            entity.setIdmetodoproduccion(generarSiguienteId());
            entity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            metodoProduccionRepository.save(entity);

            return "Método de producción registrado exitosamente con el id " + entity.getIdmetodoproduccion();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando método de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el método de producción. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando método de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el método de producción. Por favor intente nuevamente");
        }
    }

    /**
     * idmetodoproduccion no lo genera la base de datos: es un consecutivo
     * propio del negocio (L0, L1, L2, ...), calculado en Java a partir del
     * máximo existente, igual que se hace con el id de Cepa o de Pedido.
     */
    private String generarSiguienteId() {
        int siguienteConsecutivo = metodoProduccionRepository.obtenerIdsConPrefijo(PREFIJO_ID).stream()
                .mapToInt(id -> Integer.parseInt(id.substring(PREFIJO_ID.length())))
                .max()
                .orElse(-1) + 1;
        return PREFIJO_ID + siguienteConsecutivo;
    }
}
