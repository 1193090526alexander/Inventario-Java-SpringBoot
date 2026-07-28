package com.helmer.inventario.facade.pais.impl;

import com.helmer.inventario.PaisDTO;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.facade.pais.ListarPaisesUseCaseFacade;
import com.helmer.inventario.mapper.pais.PaisDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pais.ListarPaisesUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ListarPaisesUseCaseFacadeImpl implements ListarPaisesUseCaseFacade {

    private final ListarPaisesUseCase listarPaisesUseCase;
    private final PaisDtoMapper mapper;

    public ListarPaisesUseCaseFacadeImpl(ListarPaisesUseCase listarPaisesUseCase, PaisDtoMapper mapper) {
        this.listarPaisesUseCase = listarPaisesUseCase;
        this.mapper = mapper;
    }


    @Override
    public List<PaisDTO> execute(Optional<PaisDTO> dto) {
        try {
            Optional<PaisDomain> domain = dto.map(mapper::toDomain);
            return listarPaisesUseCase.execute(domain)
                    .stream()
                    .map(mapper::toDto)
                    .toList();

        }catch (ServiceCustomException exception) {
            throw exception;

        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "No se logró procesar la solicitud de listar países"
            );
        }
    }
}
