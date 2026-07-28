package com.helmer.inventario.facade.cepa.impl;

import com.helmer.inventario.EstadoCepaDTO;
import com.helmer.inventario.domain.CambioEstadoCepaComando;
import com.helmer.inventario.facade.cepa.EstadoCepaUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.EstadoCepaUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class EstadoCepaUseCaseFacadeImpl implements EstadoCepaUseCaseFacade {

    private final EstadoCepaUseCase estadoCepaUseCase;

    public EstadoCepaUseCaseFacadeImpl(EstadoCepaUseCase estadoCepaUseCase) {
        this.estadoCepaUseCase = estadoCepaUseCase;
    }

    @Override
    public String execute(EstadoCepaDTO dto, UUID idempresa) {
        try {
            CambioEstadoCepaComando comando = CambioEstadoCepaComando.de(idempresa, dto.getIdcepa(), dto.isEstado());
            return estadoCepaUseCase.execute(comando);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de cambiar estado de cepa");
        }
    }
}
