package com.helmer.inventario.usecase.empresa.impl;

import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.CambiarEstadoEmpresaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CambiarEstadoEmpresaUseCaseImpl implements CambiarEstadoEmpresaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(CambiarEstadoEmpresaUseCaseImpl.class);

    private final EmpresaRepository empresaRepository;
    private final KeycloakAdminClient keycloakAdminClient;

    public CambiarEstadoEmpresaUseCaseImpl(EmpresaRepository empresaRepository, KeycloakAdminClient keycloakAdminClient) {
        this.empresaRepository = empresaRepository;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public String execute(UUID idempresa, boolean activo) {
        try {
            EmpresaEntity empresaEntity = empresaRepository.findById(idempresa)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una empresa con id: " + idempresa,
                            "La empresa indicada no existe"
                    ));

            empresaEntity.setActivo(activo);
            empresaRepository.save(empresaEntity);

            keycloakAdminClient.cambiarEstadoUsuariosDeEmpresa(idempresa, activo);

            return "Empresa " + empresaEntity.getNombre() + (activo ? " activada" : " desactivada") + " exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando el estado de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado de la empresa");
        }
    }
}
