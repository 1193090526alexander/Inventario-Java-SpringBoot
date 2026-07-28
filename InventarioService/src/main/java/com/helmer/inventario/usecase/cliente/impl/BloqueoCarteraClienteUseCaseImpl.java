package com.helmer.inventario.usecase.cliente.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.CambioBloqueoCarteraComando;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.mapper.cliente.ClienteEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.BloqueoCarteraClienteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bloquear la cartera de una finca no solo marca el campo en la base de
 * datos: también deshabilita en Keycloak a todos los usuarios de esa finca,
 * para que ninguno pueda iniciar sesión mientras dure el bloqueo. Por eso
 * este flujo es el ÚNICO camino para cambiar bloqueo_cartera — ver el
 * comentario en ActualizarClienteUseCaseImpl.
 */
@Service
public class BloqueoCarteraClienteUseCaseImpl implements BloqueoCarteraClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(BloqueoCarteraClienteUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final ClienteEntityMapper clienteEntityMapper;
    private final KeycloakAdminClient keycloakAdminClient;

    public BloqueoCarteraClienteUseCaseImpl(
            ClienteRepository clienteRepository,
            ClienteEntityMapper clienteEntityMapper,
            KeycloakAdminClient keycloakAdminClient) {
        this.clienteRepository = clienteRepository;
        this.clienteEntityMapper = clienteEntityMapper;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    @Transactional
    public String execute(CambioBloqueoCarteraComando comando) {
        try {
            if (comando == null || comando.getIdcliente() == null) {
                throw ServiceCustomException.createBusinessException(
                        "El id del cliente llegó nulo al cambiar el bloqueo de cartera",
                        "Debe indicar la finca a la que desea cambiar el bloqueo de cartera"
                );
            }

            ClienteEntity clienteEntity = clienteRepository.findById(comando.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + comando.getIdcliente(),
                            "La finca indicada no existe"
                    ));

            ClienteDomain cliente = clienteEntityMapper.toDomain(clienteEntity);

            if (comando.isBloqueoCartera()) {
                cliente.bloquearCartera();
            } else {
                cliente.desbloquearCartera();
            }

            ClienteEntity clienteEntityActualizada = clienteEntityMapper.toEntity(cliente);
            clienteEntityActualizada.setMunicipio(clienteEntity.getMunicipio());
            clienteEntityActualizada.setTipoCultivo(clienteEntity.getTipoCultivo());

            clienteRepository.save(clienteEntityActualizada);

            // El bloqueo deshabilita el acceso; el desbloqueo lo restablece.
            keycloakAdminClient.cambiarEstadoUsuariosDeFinca(comando.getIdcliente(), !comando.isBloqueoCartera());

            return comando.isBloqueoCartera()
                    ? "Cartera bloqueada: los usuarios de esta finca ya no pueden iniciar sesión"
                    : "Cartera desbloqueada: los usuarios de esta finca pueden iniciar sesión de nuevo";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio cambiando bloqueo de cartera del cliente {}", comando != null ? comando.getIdcliente() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el bloqueo de cartera. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando bloqueo de cartera del cliente {}", comando != null ? comando.getIdcliente() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el bloqueo de cartera. Por favor intente nuevamente");
        }
    }
}
