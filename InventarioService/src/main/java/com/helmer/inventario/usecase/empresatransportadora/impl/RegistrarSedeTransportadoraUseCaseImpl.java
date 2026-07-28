package com.helmer.inventario.usecase.empresatransportadora.impl;

import com.helmer.inventario.EmpresaTransportadoraEntity;
import com.helmer.inventario.EmpresaTransportadoraRepository;
import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.SedeTransportadoraEntity;
import com.helmer.inventario.SedeTransportadoraRepository;
import com.helmer.inventario.domain.SedeTransportadoraDomain;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresatransportadora.RegistrarSedeTransportadoraUseCase;
import com.helmer.inventario.validator.empresatransportadora.EmpresaTransportadoraValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarSedeTransportadoraUseCaseImpl implements RegistrarSedeTransportadoraUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarSedeTransportadoraUseCaseImpl.class);

    private final SedeTransportadoraRepository sedeTransportadoraRepository;
    private final EmpresaTransportadoraRepository empresaTransportadoraRepository;
    private final MunicipioRepository municipioRepository;
    private final EmpresaTransportadoraValidator empresaTransportadoraValidator;
    private final EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper;

    public RegistrarSedeTransportadoraUseCaseImpl(
            SedeTransportadoraRepository sedeTransportadoraRepository,
            EmpresaTransportadoraRepository empresaTransportadoraRepository,
            MunicipioRepository municipioRepository,
            EmpresaTransportadoraValidator empresaTransportadoraValidator,
            EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper) {
        this.sedeTransportadoraRepository = sedeTransportadoraRepository;
        this.empresaTransportadoraRepository = empresaTransportadoraRepository;
        this.municipioRepository = municipioRepository;
        this.empresaTransportadoraValidator = empresaTransportadoraValidator;
        this.empresaTransportadoraEntityMapper = empresaTransportadoraEntityMapper;
    }

    @Override
    @Transactional
    public String execute(SedeTransportadoraDomain domain, UUID idempresa) {
        try {
            empresaTransportadoraValidator.validarCrearSede(domain);

            EmpresaTransportadoraEntity transportadora = empresaTransportadoraRepository.findById(domain.getIdempresatransportadora())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una empresa transportadora con id: " + domain.getIdempresatransportadora(),
                            "La empresa transportadora indicada no existe"
                    ));
            if (!transportadora.getEmpresa().getIdempresa().equals(idempresa)) {
                throw ServiceCustomException.createBusinessException(
                        "La transportadora " + transportadora.getIdempresatransportadora() + " no pertenece a la empresa " + idempresa,
                        "La empresa transportadora indicada no existe"
                );
            }

            MunicipioEntity municipio = municipioRepository.findById(domain.getMunicipio().getIdmunicipio())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un municipio con id: " + domain.getMunicipio().getIdmunicipio(),
                            "El municipio seleccionado no existe"
                    ));

            SedeTransportadoraEntity entity = empresaTransportadoraEntityMapper.toEntitySede(domain);
            entity.setEmpresaTransportadora(transportadora);
            entity.setMunicipio(municipio);
            entity.setEmpresa(transportadora.getEmpresa());
            sedeTransportadoraRepository.save(entity);

            return "Sede " + entity.getNombresede() + " registrada para " + transportadora.getNombre();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando sede transportadora", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la sede. Por favor intente nuevamente");
        }
    }
}
