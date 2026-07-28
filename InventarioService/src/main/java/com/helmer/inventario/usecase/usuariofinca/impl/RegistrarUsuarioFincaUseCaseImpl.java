package com.helmer.inventario.usecase.usuariofinca.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.UsuarioFincaDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.usuariofinca.RegistrarUsuarioFincaUseCase;
import com.helmer.inventario.validator.usuariofinca.UsuarioFincaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RegistrarUsuarioFincaUseCaseImpl implements RegistrarUsuarioFincaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarUsuarioFincaUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final UsuarioFincaValidator usuarioFincaValidator;
    private final KeycloakAdminClient keycloakAdminClient;

    public RegistrarUsuarioFincaUseCaseImpl(
            ClienteRepository clienteRepository,
            UsuarioFincaValidator usuarioFincaValidator,
            KeycloakAdminClient keycloakAdminClient) {
        this.clienteRepository = clienteRepository;
        this.usuarioFincaValidator = usuarioFincaValidator;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    public String execute(UsuarioFincaDomain domain) {
        try {
            usuarioFincaValidator.validarCrear(domain);

            ClienteEntity clienteEntity = clienteRepository.findById(domain.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + domain.getIdcliente(),
                            "La finca indicada no existe"
                    ));

            keycloakAdminClient.crearUsuarioFinca(domain);

            return "Usuario registrado exitosamente para la finca " + clienteEntity.getFinca();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando usuario de finca", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el usuario. Por favor intente nuevamente");
        }
    }
}
