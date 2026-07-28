package com.helmer.inventario.usecase.profesional.impl;

import com.helmer.inventario.domain.ProfesionalDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.profesional.ListarProfesionalUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Un profesional puede ser cualquier usuario ADMIN, USUARIO o PRODUCCION de
 * la MISMA empresa del que llama — antes esto consultaba por rol sin filtrar
 * por empresa, lo que mezclaba profesionales de otros tenants.
 */
@Service
public class ListarProfesionalUseCaseImpl implements ListarProfesionalUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarProfesionalUseCaseImpl.class);
    private static final Set<String> ROLES_ELEGIBLES = Set.of("ADMIN", "USUARIO", "PRODUCCION");

    private final KeycloakAdminClient keycloakAdminClient;

    public ListarProfesionalUseCaseImpl(KeycloakAdminClient keycloakAdminClient) {
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public List<ProfesionalDomain> execute(UUID idempresa) {
        try {
            if (idempresa == null) {
                throw ServiceCustomException.createTechnicalException(
                        "El idempresa llegó nulo al listar profesionales (sesión sin empresa resuelta)"
                );
            }
            return keycloakAdminClient.listarProfesionalesPorEmpresa(idempresa, ROLES_ELEGIBLES);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando profesionales", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de profesionales");
        }
    }
}
