package com.helmer.inventario.usecase.cliente.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.TipoCultivoEntity;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.mapper.cliente.ClienteEntityMapper;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.ActualizarClienteUseCase;
import com.helmer.inventario.validator.cliente.ClienteValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActualizarClienteUseCaseImpl implements ActualizarClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ActualizarClienteUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final MunicipioRepository municipioRepository;
    private final TipoCultivoRepository tipoCultivoRepository;
    private final ClienteValidator clienteValidator;
    private final ClienteEntityMapper clienteEntityMapper;
    private final MunicipioEntityMapper municipioEntityMapper;
    private final TipoCultivoEntityMapper tipoCultivoEntityMapper;

    public ActualizarClienteUseCaseImpl(
            ClienteRepository clienteRepository,
            MunicipioRepository municipioRepository,
            TipoCultivoRepository tipoCultivoRepository,
            ClienteValidator clienteValidator,
            ClienteEntityMapper clienteEntityMapper,
            MunicipioEntityMapper municipioEntityMapper,
            TipoCultivoEntityMapper tipoCultivoEntityMapper) {
        this.clienteRepository = clienteRepository;
        this.municipioRepository = municipioRepository;
        this.tipoCultivoRepository = tipoCultivoRepository;
        this.clienteValidator = clienteValidator;
        this.clienteEntityMapper = clienteEntityMapper;
        this.municipioEntityMapper = municipioEntityMapper;
        this.tipoCultivoEntityMapper = tipoCultivoEntityMapper;
    }

    @Override
    @Transactional
    public String execute(ClienteDomain entrante) {
        try {
            clienteValidator.validarActualizar(entrante);

            ClienteEntity clienteEntityActual = clienteRepository.findById(entrante.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + entrante.getIdcliente(),
                            "El cliente que intenta actualizar no existe"
                    ));
            ClienteDomain actual = clienteEntityMapper.toDomain(clienteEntityActual);

            MunicipioEntity municipioEntity = municipioRepository.findById(entrante.getMunicipio().getIdmunicipio())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un municipio con id: " + entrante.getMunicipio().getIdmunicipio(),
                            "El municipio seleccionado no existe"
                    ));

            TipoCultivoEntity tipoCultivoEntity = tipoCultivoRepository.findById(entrante.getTipoCultivo().getIdtipocultivo())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un tipo de cultivo con id: " + entrante.getTipoCultivo().getIdtipocultivo(),
                            "El tipo de cultivo seleccionado no existe"
                    ));

            actual.actualizarInformacion(
                    entrante.getFinca(),
                    entrante.getNit(),
                    entrante.getContacto(),
                    entrante.getEmail(),
                    entrante.getRepresentantelegal(),
                    entrante.getCorreorepresentantelegal(),
                    entrante.getDocumentorepresentante(),
                    municipioEntityMapper.toDomain(municipioEntity),
                    entrante.getDireccion(),
                    entrante.getFechainiciocontrato(),
                    entrante.getFechainicioproduccion(),
                    tipoCultivoEntityMapper.toDomain(tipoCultivoEntity),
                    entrante.isContratovigente()
            );

            if (entrante.isEstado() != actual.isEstado()) {
                if (entrante.isEstado()) {
                    actual.activar();
                } else {
                    actual.inactivar();
                }
            }

            // bloqueo_cartera NO se toca aquí a propósito: cambiarlo también debe
            // habilitar/deshabilitar en Keycloak a los usuarios de la finca (ver
            // BloqueoCarteraClienteUseCase), y esta actualización general no tiene
            // ese efecto. Así que el único camino para cambiarlo es
            // PATCH /Api/v1/cliente/{idcliente}/bloqueocartera; lo que venga en
            // "entrante" para este campo se ignora en silencio.

            ClienteEntity clienteEntityActualizada = clienteEntityMapper.toEntity(actual);
            clienteEntityActualizada.setMunicipio(municipioEntity);
            clienteEntityActualizada.setTipoCultivo(tipoCultivoEntity);

            clienteRepository.save(clienteEntityActualizada);

            return "Cliente actualizado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio actualizando cliente {}", entrante.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar el cliente. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado actualizando cliente {}", entrante.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar el cliente. Por favor intente nuevamente");
        }
    }
}
