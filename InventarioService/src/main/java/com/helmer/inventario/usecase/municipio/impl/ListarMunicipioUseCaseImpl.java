package com.helmer.inventario.usecase.municipio.impl;

import com.helmer.inventario.MunicipioEntity;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.mapper.municipio.MunicipioEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.municipio.ListarMunicipioUseCase;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ListarMunicipioUseCaseImpl implements ListarMunicipioUseCase {

    private final MunicipioRepository municipioRepository;
    private final MunicipioEntityMapper municipioEntityMapper;

    public ListarMunicipioUseCaseImpl(MunicipioRepository municipioRepository, MunicipioEntityMapper municipioEntityMapper) {
        this.municipioRepository = municipioRepository;
        this.municipioEntityMapper = municipioEntityMapper;
    }


    @Override
    public List<MunicipioDomain> execute(Optional<MunicipioDomain> domain) {
        try {
            List<MunicipioEntity> municipioEntities = municipioRepository.findAll();
            return municipioEntities.stream().map(municipioEntityMapper::toDomain).toList();
        }catch (RepositoryCustomException exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró consultar la lista de países"
            );

        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "Ocurrió un error técnico consultando la lista de países"
            );
        }
    }
}
