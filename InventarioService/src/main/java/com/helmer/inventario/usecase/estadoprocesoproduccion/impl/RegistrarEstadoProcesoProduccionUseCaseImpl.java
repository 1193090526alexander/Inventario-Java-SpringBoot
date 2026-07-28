package com.helmer.inventario.usecase.estadoprocesoproduccion.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EstadoProcesoProduccionEntity;
import com.helmer.inventario.EstadoProcesoProduccionRepository;
import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;
import com.helmer.inventario.mapper.estadoprocesoproduccion.EstadoProcesoProduccionEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadoprocesoproduccion.RegistrarEstadoProcesoProduccionUseCase;
import com.helmer.inventario.validator.estadoprocesoproduccion.EstadoProcesoProduccionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarEstadoProcesoProduccionUseCaseImpl implements RegistrarEstadoProcesoProduccionUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEstadoProcesoProduccionUseCaseImpl.class);

    private final EstadoProcesoProduccionRepository estadoProcesoProduccionRepository;
    private final EmpresaRepository empresaRepository;
    private final EstadoProcesoProduccionValidator estadoProcesoProduccionValidator;
    private final EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper;

    public RegistrarEstadoProcesoProduccionUseCaseImpl(
            EstadoProcesoProduccionRepository estadoProcesoProduccionRepository,
            EmpresaRepository empresaRepository,
            EstadoProcesoProduccionValidator estadoProcesoProduccionValidator,
            EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper) {
        this.estadoProcesoProduccionRepository = estadoProcesoProduccionRepository;
        this.empresaRepository = empresaRepository;
        this.estadoProcesoProduccionValidator = estadoProcesoProduccionValidator;
        this.estadoProcesoProduccionEntityMapper = estadoProcesoProduccionEntityMapper;
    }

    @Override
    @Transactional
    public String execute(EstadoProcesoProduccionDomain domain, UUID idempresa) {
        try {
            estadoProcesoProduccionValidator.validarCrear(domain);

            EstadoProcesoProduccionEntity entity = estadoProcesoProduccionEntityMapper.toEntity(domain);
            entity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            estadoProcesoProduccionRepository.save(entity);

            return "Fase de proceso registrada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando fase de proceso de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la fase de proceso. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando fase de proceso de producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la fase de proceso. Por favor intente nuevamente");
        }
    }
}
