package com.helmer.inventario.facade.cepacliente.impl;

import com.helmer.inventario.AsignarCepasClienteDTO;
import com.helmer.inventario.domain.AsignarCepasClienteComando;
import com.helmer.inventario.facade.cepacliente.AsignarCepasClienteUseCaseFacade;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepacliente.AsignarCepasClienteUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AsignarCepasClienteUseCaseFacadeImpl implements AsignarCepasClienteUseCaseFacade {

    private final AsignarCepasClienteUseCase asignarCepasClienteUseCase;

    public AsignarCepasClienteUseCaseFacadeImpl(AsignarCepasClienteUseCase asignarCepasClienteUseCase) {
        this.asignarCepasClienteUseCase = asignarCepasClienteUseCase;
    }

    @Override
    public String execute(AsignarCepasClienteDTO dto) {
        try {
            AsignarCepasClienteComando comando = AsignarCepasClienteComando.de(dto.getIdcliente(), dto.getIdcepas());
            return asignarCepasClienteUseCase.execute(comando);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de asignar cepas al cliente");
        }
    }
}
