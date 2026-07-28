package com.helmer.inventario.usecase.empresatransportadora.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EmpresaTransportadoraEntity;
import com.helmer.inventario.EmpresaTransportadoraRepository;
import com.helmer.inventario.domain.EmpresaTransportadoraDomain;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresatransportadora.RegistrarEmpresaTransportadoraUseCase;
import com.helmer.inventario.validator.empresatransportadora.EmpresaTransportadoraValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarEmpresaTransportadoraUseCaseImpl implements RegistrarEmpresaTransportadoraUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEmpresaTransportadoraUseCaseImpl.class);

    private final EmpresaTransportadoraRepository empresaTransportadoraRepository;
    private final EmpresaRepository empresaRepository;
    private final EmpresaTransportadoraValidator empresaTransportadoraValidator;
    private final EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper;

    public RegistrarEmpresaTransportadoraUseCaseImpl(
            EmpresaTransportadoraRepository empresaTransportadoraRepository,
            EmpresaRepository empresaRepository,
            EmpresaTransportadoraValidator empresaTransportadoraValidator,
            EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper) {
        this.empresaTransportadoraRepository = empresaTransportadoraRepository;
        this.empresaRepository = empresaRepository;
        this.empresaTransportadoraValidator = empresaTransportadoraValidator;
        this.empresaTransportadoraEntityMapper = empresaTransportadoraEntityMapper;
    }

    @Override
    @Transactional
    public String execute(EmpresaTransportadoraDomain domain, UUID idempresa) {
        try {
            empresaTransportadoraValidator.validarCrear(domain, idempresa);

            EmpresaTransportadoraEntity entity = empresaTransportadoraEntityMapper.toEntity(domain);
            entity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            empresaTransportadoraRepository.save(entity);

            return "Empresa transportadora " + entity.getNombre() + " registrada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando empresa transportadora", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la transportadora. Por favor intente nuevamente");
        }
    }
}
