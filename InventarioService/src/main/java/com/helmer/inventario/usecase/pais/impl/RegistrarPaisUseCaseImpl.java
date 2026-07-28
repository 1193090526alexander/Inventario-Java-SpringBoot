package com.helmer.inventario.usecase.pais.impl;

import com.helmer.inventario.PaisEntity;
import com.helmer.inventario.PaisRepository;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.pais.PaisEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pais.RegistrarPaisUseCase;
import com.helmer.inventario.validator.pais.PaisValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarPaisUseCaseImpl implements RegistrarPaisUseCase {


    private final PaisRepository paisRepository;
    private final PaisValidator paisValidator;
    private final PaisEntityMapper paisEntityMapper;

    public RegistrarPaisUseCaseImpl(
            PaisRepository paisRepository,
            PaisValidator paisValidator,
            PaisEntityMapper paisEntityMapper) {
        this.paisRepository = paisRepository;
        this.paisValidator = paisValidator;
        this.paisEntityMapper = paisEntityMapper;
    }

    @Override
    @Transactional
    public String execute(PaisDomain domain) {
        try {
            paisValidator.validarCreasr(domain);
            PaisEntity paisEntity = paisEntityMapper.toEntity(domain);
            paisRepository.save(paisEntity);
            return("Registro de el Laboratorio fue exitoso");
        }
     catch (ServiceCustomException exception) {
        throw exception;
    } catch (RepositoryCustomException exception) {
        throw ServiceCustomException.createTechnicalException(exception, "No se ha logrado ingresar con exito al nuevo usuario, por favor intente de nuevo");
    } catch (Exception e) {
        throw ServiceCustomException.createTechnicalException(e, "Error");
    }


    }
}
