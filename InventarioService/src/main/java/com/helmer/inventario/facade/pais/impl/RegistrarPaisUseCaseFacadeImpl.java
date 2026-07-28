package com.helmer.inventario.facade.pais.impl;

import com.helmer.inventario.PaisDTO;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.facade.pais.RegistrarPaisUseCaseFacade;
import com.helmer.inventario.mapper.pais.PaisDtoMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pais.RegistrarPaisUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegistrarPaisUseCaseFacadeImpl implements RegistrarPaisUseCaseFacade {

    private final RegistrarPaisUseCase registrarPaisUseCase;
    private final PaisDtoMapper paisDtoMapper;

    public RegistrarPaisUseCaseFacadeImpl(RegistrarPaisUseCase registrarPaisUseCase, PaisDtoMapper paisDtoMapper) {
        this.registrarPaisUseCase = registrarPaisUseCase;
        this.paisDtoMapper = paisDtoMapper;
    }


    @Override
    public String execute(PaisDTO dto) {
        try {
            PaisDomain paisDomain = paisDtoMapper.toDomain(dto);
            registrarPaisUseCase.execute(paisDomain);
            return ("");
        }catch (ServiceCustomException e) {
            throw e;
        }
        catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "Ocurrió un error ejecutando el caso de uso de enviar mensaje para eliminar el producto");
        }
    }
}
