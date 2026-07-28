package com.helmer.inventario.usecase.pais.impl;

import com.helmer.inventario.PaisEntity;
import com.helmer.inventario.PaisRepository;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.pais.PaisEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pais.ListarPaisesUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ListarPaisesUseCaseImpl implements ListarPaisesUseCase {

    private final PaisRepository paisRepository;
    private final PaisEntityMapper paisEntityMapper;

    public ListarPaisesUseCaseImpl(PaisRepository paisRepository, PaisEntityMapper paisEntityMapper) {
        this.paisRepository = paisRepository;
        this.paisEntityMapper = paisEntityMapper;
    }


    @Override
    public List<PaisDomain> execute(Optional<PaisDomain> domain) {

        try {
            List<PaisEntity> paisEntities = paisRepository.findAll();
            return paisEntities
                    .stream()
                    .map(paisEntityMapper::toDomain)
                    .toList();
        }
        catch (RepositoryCustomException exception) {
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
