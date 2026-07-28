package com.helmer.inventario.facade.municipio.impl;

import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.facade.municipio.RegistrarMunicipioUseCaseFacade;
import com.helmer.inventario.mapper.municipio.MunicipioDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.municipio.RegistrarMunicipioUseCase;
import org.springframework.stereotype.Service;

@Service
public class RegistrarMunicipioUseCaseFacadeImpl implements RegistrarMunicipioUseCaseFacade {

    private final RegistrarMunicipioUseCase registrarMunicipioUseCase;
    private final MunicipioDtoMapper municipioDtoMapper;

    public RegistrarMunicipioUseCaseFacadeImpl(RegistrarMunicipioUseCase registrarMunicipioUseCase, MunicipioDtoMapper municipioDtoMapper) {
        this.registrarMunicipioUseCase = registrarMunicipioUseCase;
        this.municipioDtoMapper = municipioDtoMapper;
    }

    @Override
    public void execute(MunicipioDTO dto) {
        try {
            MunicipioDomain municipioDomain = municipioDtoMapper.toDomain(dto);
            registrarMunicipioUseCase.execute(municipioDomain);
        } catch (ServiceCustomException e) {
            throw e;
        }
        catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error registrando el departamento");
        }
    }
}
