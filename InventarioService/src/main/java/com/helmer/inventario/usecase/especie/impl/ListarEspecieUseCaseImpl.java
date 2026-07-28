package com.helmer.inventario.usecase.especie.impl;

import com.helmer.inventario.EspecieEntity;
import com.helmer.inventario.EspecieRepository;
import com.helmer.inventario.domain.EspecieDomain;
import com.helmer.inventario.mapper.especie.EspecieEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.especie.ListarEspecieUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEspecieUseCaseImpl implements ListarEspecieUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEspecieUseCaseImpl.class);

    private final EspecieRepository especieRepository;
    private final EspecieEntityMapper especieEntityMapper;

    public ListarEspecieUseCaseImpl(EspecieRepository especieRepository, EspecieEntityMapper especieEntityMapper) {
        this.especieRepository = especieRepository;
        this.especieEntityMapper = especieEntityMapper;
    }

    @Override
    public List<EspecieDomain> execute(UUID idempresa) {
        try {
            List<EspecieEntity> especieEntities = especieRepository.findByEmpresaIdempresa(idempresa);
            return especieEntities.stream().map(especieEntityMapper::toDomain).toList();
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio listando especies", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de especies");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando especies", exception);
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error técnico consultando la lista de especies");
        }
    }
}
