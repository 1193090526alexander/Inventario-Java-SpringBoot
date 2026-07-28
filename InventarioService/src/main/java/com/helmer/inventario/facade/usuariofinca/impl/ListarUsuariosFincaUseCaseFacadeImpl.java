package com.helmer.inventario.facade.usuariofinca.impl;

import com.helmer.inventario.UsuarioFincaResumenDTO;
import com.helmer.inventario.domain.UsuarioFincaResumenDomain;
import com.helmer.inventario.facade.usuariofinca.ListarUsuariosFincaUseCaseFacade;
import com.helmer.inventario.mapper.usuariofinca.UsuarioFincaDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.usuariofinca.ListarUsuariosFincaUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarUsuariosFincaUseCaseFacadeImpl implements ListarUsuariosFincaUseCaseFacade {

    private final ListarUsuariosFincaUseCase listarUsuariosFincaUseCase;
    private final UsuarioFincaDtoMapper usuarioFincaDtoMapper;

    public ListarUsuariosFincaUseCaseFacadeImpl(ListarUsuariosFincaUseCase listarUsuariosFincaUseCase, UsuarioFincaDtoMapper usuarioFincaDtoMapper) {
        this.listarUsuariosFincaUseCase = listarUsuariosFincaUseCase;
        this.usuarioFincaDtoMapper = usuarioFincaDtoMapper;
    }

    @Override
    public List<UsuarioFincaResumenDTO> execute(UUID idcliente) {
        try {
            List<UsuarioFincaResumenDomain> usuarios = listarUsuariosFincaUseCase.execute(idcliente);
            return usuarios.stream().map(usuarioFincaDtoMapper::toResumenDto).toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de listar usuarios de finca");
        }
    }
}
