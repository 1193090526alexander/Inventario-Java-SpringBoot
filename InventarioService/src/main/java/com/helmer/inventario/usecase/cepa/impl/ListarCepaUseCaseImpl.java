package com.helmer.inventario.usecase.cepa.impl;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.ListarCepaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarCepaUseCaseImpl implements ListarCepaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarCepaUseCaseImpl.class);

    private final CepaRepository cepaRepository;
    private final CepaEntityMapper cepaEntityMapper;

    public ListarCepaUseCaseImpl(CepaRepository cepaRepository, CepaEntityMapper cepaEntityMapper) {
        this.cepaRepository = cepaRepository;
        this.cepaEntityMapper = cepaEntityMapper;
    }

    @Override
    public List<CepaDomain> execute(UUID idempresa) {
        try {
            List<CepaEntity> cepaEntities = cepaRepository.findByIdempresa(idempresa);
            return cepaEntities.stream().map(cepaEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando cepas", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de cepas");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando cepas", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de cepas");
        }
    }
}
