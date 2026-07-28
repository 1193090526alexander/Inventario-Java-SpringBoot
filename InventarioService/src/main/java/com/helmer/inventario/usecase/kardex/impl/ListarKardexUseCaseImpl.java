package com.helmer.inventario.usecase.kardex.impl;

import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.domain.KardexDomain;
import com.helmer.inventario.mapper.kardex.KardexEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.kardex.ListarKardexUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarKardexUseCaseImpl implements ListarKardexUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarKardexUseCaseImpl.class);

    private final KardexRepository kardexRepository;
    private final KardexEntityMapper kardexEntityMapper;

    public ListarKardexUseCaseImpl(KardexRepository kardexRepository, KardexEntityMapper kardexEntityMapper) {
        this.kardexRepository = kardexRepository;
        this.kardexEntityMapper = kardexEntityMapper;
    }

    @Override
    public List<KardexDomain> execute(UUID idempresa) {
        try {
            List<KardexEntity> entities = kardexRepository.findByEmpresaIdempresa(idempresa);
            return entities.stream().map(kardexEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando kardex", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de kardex");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando kardex", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de kardex");
        }
    }
}
