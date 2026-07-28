package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.domain.DespachoDomain;
import com.helmer.inventario.mapper.despacho.DespachoEntityMapper;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.ConsultarDespachoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ConsultarDespachoUseCaseImpl implements ConsultarDespachoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarDespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final DespachoEntityMapper despachoEntityMapper;

    public ConsultarDespachoUseCaseImpl(DespachoRepository despachoRepository, DespachoEntityMapper despachoEntityMapper) {
        this.despachoRepository = despachoRepository;
        this.despachoEntityMapper = despachoEntityMapper;
    }

    @Override
    public DespachoDomain execute(String idespacho) {
        try {
            return despachoRepository.findById(idespacho)
                    .map(despachoEntityMapper::toDomain)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + idespacho,
                            "El despacho indicado no existe"
                    ));
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado consultando el despacho {}", idespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar el despacho");
        }
    }
}
