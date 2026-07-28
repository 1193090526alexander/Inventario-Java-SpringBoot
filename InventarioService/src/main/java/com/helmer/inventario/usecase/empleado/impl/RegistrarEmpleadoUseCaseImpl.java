package com.helmer.inventario.usecase.empleado.impl;

import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.domain.EmpleadoDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empleado.RegistrarEmpleadoUseCase;
import com.helmer.inventario.validator.empleado.EmpleadoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RegistrarEmpleadoUseCaseImpl implements RegistrarEmpleadoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEmpleadoUseCaseImpl.class);

    private final EmpresaRepository empresaRepository;
    private final EmpleadoValidator empleadoValidator;
    private final KeycloakAdminClient keycloakAdminClient;

    public RegistrarEmpleadoUseCaseImpl(
            EmpresaRepository empresaRepository,
            EmpleadoValidator empleadoValidator,
            KeycloakAdminClient keycloakAdminClient) {
        this.empresaRepository = empresaRepository;
        this.empleadoValidator = empleadoValidator;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public String execute(EmpleadoDomain domain) {
        try {
            empleadoValidator.validarCrear(domain);

            EmpresaEntity empresaEntity = empresaRepository.findById(domain.getIdempresa())
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe una empresa con id: " + domain.getIdempresa() + " (idempresa del ADMIN autenticado)"
                    ));

            keycloakAdminClient.crearUsuarioEmpleado(empresaEntity.getIdempresa(), domain);

            return "Empleado " + domain.getNombreCompleto() + " registrado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando empleado", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el empleado. Por favor intente nuevamente");
        }
    }
}
