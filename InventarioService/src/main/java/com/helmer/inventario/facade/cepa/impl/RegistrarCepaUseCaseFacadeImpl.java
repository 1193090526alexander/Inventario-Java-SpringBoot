package com.helmer.inventario.facade.cepa.impl;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.facade.cepa.RegistrarCepaUseCaseFacade;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.RegistrarCepaUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegistrarCepaUseCaseFacadeImpl implements RegistrarCepaUseCaseFacade {

    private final RegistrarCepaUseCase registrarCepaUseCase;
    private final CepaDtoMapper cepaDtoMapper;

    public RegistrarCepaUseCaseFacadeImpl(RegistrarCepaUseCase registrarCepaUseCase, CepaDtoMapper cepaDtoMapper) {
        this.registrarCepaUseCase = registrarCepaUseCase;
        this.cepaDtoMapper = cepaDtoMapper;
    }

    @Override
    public String execute(CepaDTO dto, UUID idempresa) {
        try {
            CepaDomain cepaDomain = cepaDtoMapper.toDomain(dto);
            return registrarCepaUseCase.execute(cepaDomain, idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar cepa");
        }
    }
}
