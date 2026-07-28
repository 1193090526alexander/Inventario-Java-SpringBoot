package com.helmer.inventario.usecase.empleado.impl;

import com.helmer.inventario.domain.EmpleadoResumenDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empleado.ListarEmpleadoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEmpleadoUseCaseImpl implements ListarEmpleadoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEmpleadoUseCaseImpl.class);

    private final KeycloakAdminClient keycloakAdminClient;

    public ListarEmpleadoUseCaseImpl(KeycloakAdminClient keycloakAdminClient) {
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public List<EmpleadoResumenDomain> execute(UUID idempresa) {
        try {
            if (idempresa == null) {
                throw ServiceCustomException.createTechnicalException(
                        "El idempresa llegó nulo al listar empleados (sesión del ADMIN sin empresa resuelta)"
                );
            }
            return keycloakAdminClient.listarEmpleadosPorEmpresa(idempresa);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando empleados de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los empleados de la empresa");
        }
    }
}
