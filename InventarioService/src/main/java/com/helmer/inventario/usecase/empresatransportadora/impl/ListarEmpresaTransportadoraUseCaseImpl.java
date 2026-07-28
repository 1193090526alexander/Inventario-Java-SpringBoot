package com.helmer.inventario.usecase.empresatransportadora.impl;

import com.helmer.inventario.EmpresaTransportadoraRepository;
import com.helmer.inventario.domain.EmpresaTransportadoraDomain;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresatransportadora.ListarEmpresaTransportadoraUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEmpresaTransportadoraUseCaseImpl implements ListarEmpresaTransportadoraUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarEmpresaTransportadoraUseCaseImpl.class);

    private final EmpresaTransportadoraRepository empresaTransportadoraRepository;
    private final EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper;

    public ListarEmpresaTransportadoraUseCaseImpl(
            EmpresaTransportadoraRepository empresaTransportadoraRepository, EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper) {
        this.empresaTransportadoraRepository = empresaTransportadoraRepository;
        this.empresaTransportadoraEntityMapper = empresaTransportadoraEntityMapper;
    }

    @Override
    public List<EmpresaTransportadoraDomain> execute(UUID idempresa) {
        try {
            return empresaTransportadoraRepository.findByEmpresaIdempresa(idempresa).stream()
                    .map(empresaTransportadoraEntityMapper::toDomain)
                    .toList();
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando empresas transportadoras de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las transportadoras");
        }
    }
}
