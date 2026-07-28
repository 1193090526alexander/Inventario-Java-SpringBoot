package com.helmer.inventario.usecase.cliente.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.TipoCultivoEntity;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.mapper.cliente.ClienteEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cliente.RegistrarClienteUseCase;
import com.helmer.inventario.usecase.sede.RegistrarSedePrincipalUseCase;
import com.helmer.inventario.validator.cliente.ClienteValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarClienteUseCaseImpl implements RegistrarClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarClienteUseCaseImpl.class);

    private final ClienteRepository clienteRepository;
    private final MunicipioRepository municipioRepository;
    private final TipoCultivoRepository tipoCultivoRepository;
    private final EmpresaRepository empresaRepository;
    private final ClienteValidator clienteValidator;
    private final ClienteEntityMapper clienteEntityMapper;
    private final RegistrarSedePrincipalUseCase registrarSedePrincipalUseCase;

    public RegistrarClienteUseCaseImpl(
            ClienteRepository clienteRepository,
            MunicipioRepository municipioRepository,
            TipoCultivoRepository tipoCultivoRepository,
            EmpresaRepository empresaRepository,
            ClienteValidator clienteValidator,
            ClienteEntityMapper clienteEntityMapper,
            RegistrarSedePrincipalUseCase registrarSedePrincipalUseCase) {
        this.clienteRepository = clienteRepository;
        this.municipioRepository = municipioRepository;
        this.tipoCultivoRepository = tipoCultivoRepository;
        this.empresaRepository = empresaRepository;
        this.clienteValidator = clienteValidator;
        this.clienteEntityMapper = clienteEntityMapper;
        this.registrarSedePrincipalUseCase = registrarSedePrincipalUseCase;
    }

    @Override
    @Transactional
    public String execute(ClienteDomain domain, UUID idempresa) {
        try {
            clienteValidator.validarCrear(domain);

            MunicipioEntity municipioEntity = municipioRepository.findById(domain.getMunicipio().getIdmunicipio())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un municipio con id: " + domain.getMunicipio().getIdmunicipio(),
                            "El municipio seleccionado no existe"
                    ));

            TipoCultivoEntity tipoCultivoEntity = tipoCultivoRepository.findById(domain.getTipoCultivo().getIdtipocultivo())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un tipo de cultivo con id: " + domain.getTipoCultivo().getIdtipocultivo(),
                            "El tipo de cultivo seleccionado no existe"
                    ));

            ClienteEntity clienteEntity = clienteEntityMapper.toEntity(domain);
            clienteEntity.setMunicipio(municipioEntity);
            clienteEntity.setTipoCultivo(tipoCultivoEntity);
            clienteEntity.setEmpresa(empresaRepository.getReferenceById(idempresa));

            clienteRepository.save(clienteEntity);
            registrarSedePrincipalUseCase.execute(clienteEntity);

            return "Cliente registrado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando cliente", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el cliente. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando cliente", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el cliente. Por favor intente nuevamente");
        }
    }
}
