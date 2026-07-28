package com.helmer.inventario.usecase.tipocultivo.impl;

import com.helmer.inventario.TipoCultivoEntity;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipocultivo.ListarTipoCultivoUseCase;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class ListarTipoCultivoUseCaseImpl implements ListarTipoCultivoUseCase {

    private final TipoCultivoRepository tipoCultivoRepository;
    private final TipoCultivoEntityMapper tipoCultivoEntityMapper;

    public ListarTipoCultivoUseCaseImpl(TipoCultivoRepository tipoCultivoRepository, TipoCultivoEntityMapper tipoCultivoEntityMapper) {
        this.tipoCultivoRepository = tipoCultivoRepository;
        this.tipoCultivoEntityMapper = tipoCultivoEntityMapper;
    }


    @Override
    public List<TipoCultivoDomain> execute(UUID idempresa) {
        try {
            List<TipoCultivoEntity> tipoCultivoEntities = tipoCultivoRepository.findByEmpresaIdempresa(idempresa);
            return tipoCultivoEntities
                    .stream()
                    .map(tipoCultivoEntityMapper::toDomain)
                    .toList();
        }catch (RepositoryCustomException exception) {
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
