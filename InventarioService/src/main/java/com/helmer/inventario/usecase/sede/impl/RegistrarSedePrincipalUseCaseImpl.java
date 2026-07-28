package com.helmer.inventario.usecase.sede.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.SedeRepository;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.sede.SedeEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.sede.RegistrarSedePrincipalUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reutiliza los datos de contacto y ubicación que el cliente ya diligenció para
 * crear su sede principal. No pasa por SedeValidator porque esos mismos datos ya
 * fueron validados por ClienteValidator con reglas equivalentes (representante
 * legal como nombre de contacto, contacto como teléfono, email como correo).
 */
@Service
public class RegistrarSedePrincipalUseCaseImpl implements RegistrarSedePrincipalUseCase {

    private static final String NOMBRE_SEDE_PRINCIPAL = "Sede principal";

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarSedePrincipalUseCaseImpl.class);

    private final SedeRepository sedeRepository;
    private final SedeEntityMapper sedeEntityMapper;

    public RegistrarSedePrincipalUseCaseImpl(SedeRepository sedeRepository, SedeEntityMapper sedeEntityMapper) {
        this.sedeRepository = sedeRepository;
        this.sedeEntityMapper = sedeEntityMapper;
    }

    @Override
    @Transactional
    public void execute(ClienteEntity clienteEntity) {
        try {
            SedeDomain sedePrincipal = SedeDomain.builder()
                    .nombresede(NOMBRE_SEDE_PRINCIPAL)
                    .direccion(clienteEntity.getDireccion())
                    .nombrecontacto(clienteEntity.getRepresentantelegal())
                    .telefonocontacto(clienteEntity.getContacto())
                    .correocontacto(clienteEntity.getEmail())
                    .principal(true)
                    .idcliente(clienteEntity.getIdcliente())
                    .build();

            SedeEntity sedeEntity = sedeEntityMapper.toEntity(sedePrincipal);
            sedeEntity.setCliente(clienteEntity);
            sedeEntity.setMunicipio(clienteEntity.getMunicipio());
            sedeEntity.setEmpresa(clienteEntity.getEmpresa());

            sedeRepository.save(sedeEntity);
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio creando la sede principal del cliente {}", clienteEntity.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "El cliente se registró, pero no se logró crear su sede principal");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado creando la sede principal del cliente {}", clienteEntity.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "El cliente se registró, pero no se logró crear su sede principal");
        }
    }
}
