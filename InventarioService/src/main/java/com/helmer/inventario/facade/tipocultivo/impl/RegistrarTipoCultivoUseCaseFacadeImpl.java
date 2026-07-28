package com.helmer.inventario.facade.tipocultivo.impl;

import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.facade.tipocultivo.RegistrarTipoCultivoUseCaseFacade;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.tipocultivo.RegistrarTipoCultivoUseCase;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegistrarTipoCultivoUseCaseFacadeImpl implements RegistrarTipoCultivoUseCaseFacade {

    private final RegistrarTipoCultivoUseCase useCase;
    private final TipoCultivoDtoMapper mapper;

    public RegistrarTipoCultivoUseCaseFacadeImpl(RegistrarTipoCultivoUseCase useCase, TipoCultivoDtoMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @Override
    public void execute(TipoCultivoDTO dto, UUID idempresa) {
        try {
            TipoCultivoDomain domain = mapper.toDomain(dto);
            useCase.execute(domain, idempresa);
        }catch (ServiceCustomException e) {
            throw e;
        }
        catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de enviar mensaje para eliminar el producto");
        }
    }
}
