package com.helmer.inventario.facade.usuariofinca.impl;

import com.helmer.inventario.UsuarioFincaDTO;
import com.helmer.inventario.domain.UsuarioFincaDomain;
import com.helmer.inventario.facade.usuariofinca.RegistrarUsuarioFincaUseCaseFacade;
import com.helmer.inventario.mapper.usuariofinca.UsuarioFincaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.usuariofinca.RegistrarUsuarioFincaUseCase;
import org.springframework.stereotype.Service;

@Service
public class RegistrarUsuarioFincaUseCaseFacadeImpl implements RegistrarUsuarioFincaUseCaseFacade {

    private final RegistrarUsuarioFincaUseCase registrarUsuarioFincaUseCase;
    private final UsuarioFincaDtoMapper usuarioFincaDtoMapper;

    public RegistrarUsuarioFincaUseCaseFacadeImpl(RegistrarUsuarioFincaUseCase registrarUsuarioFincaUseCase, UsuarioFincaDtoMapper usuarioFincaDtoMapper) {
        this.registrarUsuarioFincaUseCase = registrarUsuarioFincaUseCase;
        this.usuarioFincaDtoMapper = usuarioFincaDtoMapper;
    }

    @Override
    public String execute(UsuarioFincaDTO dto) {
        try {
            UsuarioFincaDomain domain = usuarioFincaDtoMapper.toDomain(dto);
            return registrarUsuarioFincaUseCase.execute(domain);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de registrar usuario de finca");
        }
    }
}
