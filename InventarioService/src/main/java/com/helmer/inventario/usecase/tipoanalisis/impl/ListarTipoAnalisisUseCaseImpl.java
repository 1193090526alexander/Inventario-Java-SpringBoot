package com.helmer.inventario.usecase.tipoanalisis.impl;

import com.helmer.inventario.TipoAnalisisRepository;
import com.helmer.inventario.domain.TipoAnalisisDomain;
import com.helmer.inventario.mapper.tipoanalisis.TipoAnalisisEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipoanalisis.ListarTipoAnalisisUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarTipoAnalisisUseCaseImpl implements ListarTipoAnalisisUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarTipoAnalisisUseCaseImpl.class);

    private final TipoAnalisisRepository tipoAnalisisRepository;
    private final TipoAnalisisEntityMapper tipoAnalisisEntityMapper;

    public ListarTipoAnalisisUseCaseImpl(
            TipoAnalisisRepository tipoAnalisisRepository,
            TipoAnalisisEntityMapper tipoAnalisisEntityMapper) {
        this.tipoAnalisisRepository = tipoAnalisisRepository;
        this.tipoAnalisisEntityMapper = tipoAnalisisEntityMapper;
    }

    @Override
    public List<TipoAnalisisDomain> execute(UUID idempresa) {
        try {
            return tipoAnalisisRepository.findByEmpresaIdempresa(idempresa).stream()
                    .map(tipoAnalisisEntityMapper::toDomain)
                    .toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando tipos de análisis", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de tipos de análisis");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando tipos de análisis", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de tipos de análisis");
        }
    }
}
