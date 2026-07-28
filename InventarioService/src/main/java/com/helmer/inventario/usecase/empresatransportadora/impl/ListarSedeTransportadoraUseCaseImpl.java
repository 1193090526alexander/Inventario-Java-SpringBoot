package com.helmer.inventario.usecase.empresatransportadora.impl;

import com.helmer.inventario.SedeTransportadoraRepository;
import com.helmer.inventario.domain.SedeTransportadoraDomain;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresatransportadora.ListarSedeTransportadoraUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarSedeTransportadoraUseCaseImpl implements ListarSedeTransportadoraUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarSedeTransportadoraUseCaseImpl.class);

    private final SedeTransportadoraRepository sedeTransportadoraRepository;
    private final EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper;

    public ListarSedeTransportadoraUseCaseImpl(
            SedeTransportadoraRepository sedeTransportadoraRepository, EmpresaTransportadoraEntityMapper empresaTransportadoraEntityMapper) {
        this.sedeTransportadoraRepository = sedeTransportadoraRepository;
        this.empresaTransportadoraEntityMapper = empresaTransportadoraEntityMapper;
    }

    @Override
    public List<SedeTransportadoraDomain> execute(UUID idempresatransportadora) {
        try {
            return sedeTransportadoraRepository.findByEmpresaTransportadoraIdempresatransportadora(idempresatransportadora).stream()
                    .map(empresaTransportadoraEntityMapper::toDomainSede)
                    .toList();
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando sedes de la transportadora {}", idempresatransportadora, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar las sedes de la transportadora");
        }
    }
}
