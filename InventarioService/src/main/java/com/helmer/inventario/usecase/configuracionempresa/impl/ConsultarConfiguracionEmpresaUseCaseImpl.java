package com.helmer.inventario.usecase.configuracionempresa.impl;

import com.helmer.inventario.ConfiguracionEmpresaEntity;
import com.helmer.inventario.ConfiguracionEmpresaRepository;
import com.helmer.inventario.domain.ConfiguracionEmpresaDomain;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.configuracionempresa.ConsultarConfiguracionEmpresaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConsultarConfiguracionEmpresaUseCaseImpl implements ConsultarConfiguracionEmpresaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarConfiguracionEmpresaUseCaseImpl.class);

    private final ConfiguracionEmpresaRepository configuracionEmpresaRepository;

    public ConsultarConfiguracionEmpresaUseCaseImpl(ConfiguracionEmpresaRepository configuracionEmpresaRepository) {
        this.configuracionEmpresaRepository = configuracionEmpresaRepository;
    }

    @Override
    public ConfiguracionEmpresaDomain execute(UUID idempresa) {
        try {
            ConfiguracionEmpresaEntity entity = configuracionEmpresaRepository.findById(idempresa)
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe la configuración de esta empresa. Verifique la siembra de datos en configuracionempresa"
                    ));
            return new ConfiguracionEmpresaDomain(
                    entity.getLitrosporlote(),
                    entity.getNombreempresa(),
                    entity.getLogo(),
                    entity.getColor(),
                    entity.getCorreo(),
                    entity.getTelefono(),
                    entity.getDireccion(),
                    entity.getNit(),
                    entity.getDescripcion()
            );
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio consultando la configuración de empresa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la configuración de la empresa");
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado consultando la configuración de empresa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la configuración de la empresa");
        }
    }
}
