package com.helmer.inventario.facade.municipio.impl;

import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.facade.municipio.ListarMunicipioUseCaseFacade;
import com.helmer.inventario.mapper.municipio.MunicipioDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.municipio.ListarMunicipioUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ListarMunicipioUseCaseFacadeImpl implements ListarMunicipioUseCaseFacade {

    private final MunicipioDtoMapper municipioDtoMapper;
    private final ListarMunicipioUseCase listarMunicipioUseCase;

    public ListarMunicipioUseCaseFacadeImpl(MunicipioDtoMapper municipioDtoMapper, ListarMunicipioUseCase listarMunicipioUseCase) {
        this.municipioDtoMapper = municipioDtoMapper;
        this.listarMunicipioUseCase = listarMunicipioUseCase;
    }

    @Override
    public List<MunicipioDTO> execute(Optional<MunicipioDTO> dto) {
        try {
            Optional<MunicipioDomain> municipioDomain = dto.map(municipioDtoMapper::toDomain);
            return listarMunicipioUseCase.execute(municipioDomain)
                    .stream()
                    .map(municipioDtoMapper::toDto)
                    .toList();
        }catch (ServiceCustomException exception) {
            throw exception;

        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró procesar la solicitud de listar Municipios"
            );
        }
    }
}
