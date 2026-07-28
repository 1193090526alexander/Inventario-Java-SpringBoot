package com.helmer.inventario.usecase.tipoanalisis.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.TipoAnalisisEntity;
import com.helmer.inventario.TipoAnalisisRepository;
import com.helmer.inventario.domain.TipoAnalisisDomain;
import com.helmer.inventario.mapper.tipoanalisis.TipoAnalisisEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipoanalisis.RegistrarTipoAnalisisUseCase;
import com.helmer.inventario.validator.tipoanalisis.TipoAnalisisValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarTipoAnalisisUseCaseImpl implements RegistrarTipoAnalisisUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarTipoAnalisisUseCaseImpl.class);

    private final TipoAnalisisRepository tipoAnalisisRepository;
    private final EmpresaRepository empresaRepository;
    private final TipoAnalisisValidator tipoAnalisisValidator;
    private final TipoAnalisisEntityMapper tipoAnalisisEntityMapper;

    public RegistrarTipoAnalisisUseCaseImpl(
            TipoAnalisisRepository tipoAnalisisRepository,
            EmpresaRepository empresaRepository,
            TipoAnalisisValidator tipoAnalisisValidator,
            TipoAnalisisEntityMapper tipoAnalisisEntityMapper) {
        this.tipoAnalisisRepository = tipoAnalisisRepository;
        this.empresaRepository = empresaRepository;
        this.tipoAnalisisValidator = tipoAnalisisValidator;
        this.tipoAnalisisEntityMapper = tipoAnalisisEntityMapper;
    }

    @Override
    @Transactional
    public String execute(TipoAnalisisDomain domain, UUID idempresa) {
        try {
            tipoAnalisisValidator.validarCrear(domain);

            TipoAnalisisEntity entity = tipoAnalisisEntityMapper.toEntity(domain);
            entity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            tipoAnalisisRepository.save(entity);

            return "Tipo de análisis registrado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando tipo de análisis", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el tipo de análisis. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando tipo de análisis", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el tipo de análisis. Por favor intente nuevamente");
        }
    }
}
