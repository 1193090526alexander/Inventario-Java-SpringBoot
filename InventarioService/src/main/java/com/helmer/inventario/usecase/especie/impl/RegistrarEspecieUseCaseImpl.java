package com.helmer.inventario.usecase.especie.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EspecieEntity;
import com.helmer.inventario.EspecieRepository;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.especie.EspecieEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.especie.RegistrarEspecieUseCase;
import com.helmer.inventario.validator.especie.EspecieValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarEspecieUseCaseImpl implements RegistrarEspecieUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEspecieUseCaseImpl.class);

    private final EspecieRepository especieRepository;
    private final EmpresaRepository empresaRepository;
    private final EspecieValidator especieValidator;
    private final EspecieEntityMapper especieEntityMapper;

    public RegistrarEspecieUseCaseImpl(
            EspecieRepository especieRepository,
            EmpresaRepository empresaRepository,
            EspecieValidator especieValidator,
            EspecieEntityMapper especieEntityMapper) {
        this.especieRepository = especieRepository;
        this.empresaRepository = empresaRepository;
        this.especieValidator = especieValidator;
        this.especieEntityMapper = especieEntityMapper;
    }

    @Override
    @Transactional
    public String execute(EspecieDomain domain, UUID idempresa) {
        try {
            especieValidator.validarCrear(domain);

            EspecieEntity especieEntity = especieEntityMapper.toEntity(domain);
            especieEntity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            especieRepository.save(especieEntity);

            return "Especie registrada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando especie", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la especie. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando especie", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la especie. Por favor intente nuevamente");
        }
    }
}
