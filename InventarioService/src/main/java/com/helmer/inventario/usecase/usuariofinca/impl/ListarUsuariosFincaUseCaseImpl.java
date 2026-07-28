package com.helmer.inventario.usecase.usuariofinca.impl;

import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.UsuarioFincaResumenDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.usuariofinca.ListarUsuariosFincaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarUsuariosFincaUseCaseImpl implements ListarUsuariosFincaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarUsuariosFincaUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final KeycloakAdminClient keycloakAdminClient;

    public ListarUsuariosFincaUseCaseImpl(ClienteRepository clienteRepository, KeycloakAdminClient keycloakAdminClient) {
        this.clienteRepository = clienteRepository;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public List<UsuarioFincaResumenDomain> execute(UUID idcliente) {
        try {
            if (idcliente == null) {
                throw ServiceCustomException.createBusinessException(
                        "El id del cliente llegó nulo al listar usuarios de finca",
                        "Debe indicar la finca de la cual desea consultar los usuarios"
                );
            }
            if (!clienteRepository.existsById(idcliente)) {
                throw ServiceCustomException.createBusinessException(
                        "No existe un cliente con id: " + idcliente,
                        "La finca indicada no existe"
                );
            }

            return keycloakAdminClient.listarUsuariosPorFinca(idcliente);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando usuarios de la finca {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los usuarios de la finca");
        }
    }
}
