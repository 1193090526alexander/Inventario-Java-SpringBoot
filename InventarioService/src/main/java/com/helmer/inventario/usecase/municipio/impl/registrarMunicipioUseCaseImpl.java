package com.helmer.inventario.usecase.municipio.impl;

import com.helmer.inventario.*;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.municipio.RegistrarMunicipioUseCase;
import com.helmer.inventario.validator.municipio.MunicipioValidator;
import org.springframework.stereotype.Service;

@Service
public class registrarMunicipioUseCaseImpl implements RegistrarMunicipioUseCase {


    private final MunicipioRepository municipioRepository;
    private final MunicipioValidator municipioValidator;
    private final MunicipioEntityMapper municipioEntityMapper;
    private final DepartamentoRepository departamentoRepository;

    public registrarMunicipioUseCaseImpl(MunicipioRepository municipioRepository, MunicipioValidator municipioValidator, MunicipioEntityMapper municipioEntityMapper, DepartamentoRepository departamentoRepository) {
        this.municipioRepository = municipioRepository;
        this.municipioValidator = municipioValidator;
        this.municipioEntityMapper = municipioEntityMapper;
        this.departamentoRepository = departamentoRepository;
    }

    @Override
    public void execute(MunicipioDomain domain) {
        try {
            municipioValidator.validator(domain);

            DepartamentoEntity departamentoEntity = departamentoRepository.findByNombreIgnoreCase(
                    domain
                            .getDepartamento().
                            getNombre().
                            trim()).orElseThrow(() -> ServiceCustomException.createBusinessException("No existe país con nombre: " + domain.getDepartamento().getNombre(),
                            "El país seleccionado no existe"));
            MunicipioEntity  municipioEntity = municipioEntityMapper.toEntity(domain);
            municipioEntity.setDepartamento(departamentoEntity);
            municipioRepository.save(municipioEntity);
        }catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el municipio. Por favor intente nuevamente");
        } catch (Exception e) {
            throw ServiceCustomException.createTechnicalException(e, "No se logró registrar el municipio. Por favor intente nuevamente");
        }
    }
}
