package com.helmer.inventario.usecase.tipocultivo.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.TipoCultivoEntity;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipocultivo.RegistrarTipoCultivoUseCase;
import com.helmer.inventario.validator.tipocultivo.TipoCultivoValidator;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegistrarTipoCultivoUseCaseImpl implements RegistrarTipoCultivoUseCase {

    private final TipoCultivoRepository Repository;
    private final EmpresaRepository empresaRepository;
    private final TipoCultivoEntityMapper mapper;
    private final TipoCultivoValidator validator;

    public RegistrarTipoCultivoUseCaseImpl(
            TipoCultivoRepository repository,
            EmpresaRepository empresaRepository,
            TipoCultivoEntityMapper mapper,
            TipoCultivoValidator validator) {
        Repository = repository;
        this.empresaRepository = empresaRepository;
        this.mapper = mapper;
        this.validator = validator;
    }

    @Override
    public void execute(TipoCultivoDomain domain, UUID idempresa) {

        try {
            validator.validarCrear(domain);
            TipoCultivoEntity entity = mapper.toEntity(domain);
            entity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            Repository.save(entity);
        }catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            throw ServiceCustomException.createTechnicalException(exception, "No se ha logrado ingresar con exito al nuevo usuario, por favor intente de nuevo");
        } catch (Exception e) {
            throw ServiceCustomException.createTechnicalException(e, "Error");
        }
    }
}
