package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.domain.DespachoDomain;
import com.helmer.inventario.mapper.despacho.DespachoEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.ListarDespachoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarDespachoUseCaseImpl implements ListarDespachoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarDespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final DespachoEntityMapper despachoEntityMapper;

    public ListarDespachoUseCaseImpl(DespachoRepository despachoRepository, DespachoEntityMapper despachoEntityMapper) {
        this.despachoRepository = despachoRepository;
        this.despachoEntityMapper = despachoEntityMapper;
    }

    @Override
    public List<DespachoDomain> execute(UUID idempresa) {
        try {
            return despachoRepository.findByEmpresaIdempresa(idempresa).stream()
                    .map(despachoEntityMapper::toDomain)
                    .toList();
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando despachos de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los despachos");
        }
    }
}
