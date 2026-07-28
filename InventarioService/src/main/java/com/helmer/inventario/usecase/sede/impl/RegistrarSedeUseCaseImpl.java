package com.helmer.inventario.usecase.sede.impl;

import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.SedeRepository;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.sede.SedeEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.sede.RegistrarSedeUseCase;
import com.helmer.inventario.validator.sede.SedeValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarSedeUseCaseImpl implements RegistrarSedeUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarSedeUseCaseImpl.class);

    private final SedeRepository sedeRepository;
    private final ClienteRepository clienteRepository;
    private final MunicipioRepository municipioRepository;
    private final SedeValidator sedeValidator;
    private final SedeEntityMapper sedeEntityMapper;

    public RegistrarSedeUseCaseImpl(
            SedeRepository sedeRepository,
            ClienteRepository clienteRepository,
            MunicipioRepository municipioRepository,
            SedeValidator sedeValidator,
            SedeEntityMapper sedeEntityMapper) {
        this.sedeRepository = sedeRepository;
        this.clienteRepository = clienteRepository;
        this.municipioRepository = municipioRepository;
        this.sedeValidator = sedeValidator;
        this.sedeEntityMapper = sedeEntityMapper;
    }

    @Override
    @Transactional
    public String execute(SedeDomain domain) {
        try {
            sedeValidator.validarCrear(domain);

            ClienteEntity clienteEntity = clienteRepository.findById(domain.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + domain.getIdcliente(),
                            "El cliente indicado no existe"
                    ));

            MunicipioEntity municipioEntity = municipioRepository.findById(domain.getMunicipio().getIdmunicipio())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un municipio con id: " + domain.getMunicipio().getIdmunicipio(),
                            "El municipio seleccionado no existe"
                    ));

            SedeEntity sedeEntity = sedeEntityMapper.toEntity(domain);
            sedeEntity.setCliente(clienteEntity);
            sedeEntity.setMunicipio(municipioEntity);
            sedeEntity.setEmpresa(clienteEntity.getEmpresa());

            sedeRepository.save(sedeEntity);

            return "Sede registrada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando sede", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la sede. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando sede", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la sede. Por favor intente nuevamente");
        }
    }
}
