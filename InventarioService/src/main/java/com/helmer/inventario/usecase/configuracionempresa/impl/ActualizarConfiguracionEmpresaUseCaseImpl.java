package com.helmer.inventario.usecase.configuracionempresa.impl;

import com.helmer.inventario.ConfiguracionEmpresaEntity;
import com.helmer.inventario.ConfiguracionEmpresaRepository;
import com.helmer.inventario.domain.ConfiguracionEmpresaDomain;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.configuracionempresa.ActualizarConfiguracionEmpresaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ActualizarConfiguracionEmpresaUseCaseImpl implements ActualizarConfiguracionEmpresaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ActualizarConfiguracionEmpresaUseCaseImpl.class);

    private final ConfiguracionEmpresaRepository configuracionEmpresaRepository;

    public ActualizarConfiguracionEmpresaUseCaseImpl(ConfiguracionEmpresaRepository configuracionEmpresaRepository) {
        this.configuracionEmpresaRepository = configuracionEmpresaRepository;
    }

    @Override
    @Transactional
    public String execute(ConfiguracionEmpresaDomain domain, UUID idempresa) {
        try {
            validar(domain);

            ConfiguracionEmpresaEntity entity = configuracionEmpresaRepository.findById(idempresa)
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe la configuración de esta empresa. Verifique la siembra de datos en configuracionempresa"
                    ));
            entity.setLitrosporlote(domain.getLitrosporlote());
            entity.setNombreempresa(domain.getNombreempresa());
            entity.setLogo(domain.getLogo());
            entity.setColor(domain.getColor());
            entity.setCorreo(domain.getCorreo());
            entity.setTelefono(domain.getTelefono());
            entity.setDireccion(domain.getDireccion());
            entity.setNit(domain.getNit());
            entity.setDescripcion(domain.getDescripcion());
            configuracionEmpresaRepository.save(entity);

            return "Configuración de la empresa actualizada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio actualizando la configuración de empresa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar la configuración de la empresa. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado actualizando la configuración de empresa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar la configuración de la empresa. Por favor intente nuevamente");
        }
    }

    private void validar(ConfiguracionEmpresaDomain domain) {
        if (domain == null || domain.getLitrosporlote() == null) {
            throw ServiceCustomException.createBusinessException(
                    "Los litros por lote llegaron nulos",
                    "Debe indicar la cantidad de litros por lote"
            );
        }
        if (domain.getLitrosporlote() < 0) {
            throw ServiceCustomException.createBusinessException(
                    "Los litros por lote son negativos: " + domain.getLitrosporlote(),
                    "Los litros por lote no pueden ser negativos"
            );
        }
    }
}
