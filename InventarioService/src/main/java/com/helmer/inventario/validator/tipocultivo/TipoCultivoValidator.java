package com.helmer.inventario.validator.tipocultivo;

import com.helmer.exception.BusinessException;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.TipoCultivoDomain;
import org.springframework.stereotype.Component;

@Component
public class TipoCultivoValidator {
    private final TipoCultivoRepository repository;

    public TipoCultivoValidator(TipoCultivoRepository repository) {
        this.repository = repository;
    }

    public void validarCrear(TipoCultivoDomain domain) {
        validarDominio(domain);
        validarNombreObligatorio(domain.getTipo());
        validarLongitudNombre(domain.getTipo());
        validarTipoCultivoNoExiste(domain.getTipo());
    }

    private void validarDominio(TipoCultivoDomain domain) {
        if(domain == null) {
            throw new IllegalArgumentException("El domain es obligatorio");
        }
    }

    private void validarNombreObligatorio(String tipo) {
        if(tipo == null) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
    }
    private void validarLongitudNombre(String tipo) {
        if (tipo.trim().length()<3 ){
            throw new IllegalArgumentException("El nombre del tipo cultivo debe tener al menos 3 caratceres");
        }
    }

    private void validarTipoCultivoNoExiste(String tipo) throws BusinessException {
        if (repository.existsByTipoIgnoreCase(tipo.trim())){
            throw new BusinessException("Ya existe un tipo cultivo registrado con ese nombre");
        }
    }
}
