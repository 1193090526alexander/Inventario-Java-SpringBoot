package com.helmer.inventario.facade.tipocultivo.impl;

import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.facade.tipocultivo.ListarTipoCultivoUseCaseFacade;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipocultivo.ListarTipoCultivoUseCase;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class ListarTipoCultivoUseCaseFacadeImpl implements ListarTipoCultivoUseCaseFacade {

    private final ListarTipoCultivoUseCase useCase;
    private final TipoCultivoDtoMapper mapper;

    public ListarTipoCultivoUseCaseFacadeImpl(ListarTipoCultivoUseCase useCase, TipoCultivoDtoMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @Override
    public List<TipoCultivoDTO> execute(UUID idempresa) {
        try {
            return useCase.execute(idempresa).stream().map(mapper::toDto).toList();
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
