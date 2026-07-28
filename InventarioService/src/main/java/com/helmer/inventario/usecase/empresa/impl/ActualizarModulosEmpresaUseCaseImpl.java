package com.helmer.inventario.usecase.empresa.impl;

import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaModuloEntity;
import com.helmer.inventario.EmpresaModuloRepository;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.ActualizarModulosEmpresaUseCase;
import com.helmer.inventario.validator.empresa.EmpresaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ActualizarModulosEmpresaUseCaseImpl implements ActualizarModulosEmpresaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ActualizarModulosEmpresaUseCaseImpl.class);

    private final EmpresaRepository empresaRepository;
    private final EmpresaModuloRepository empresaModuloRepository;
    private final EmpresaValidator empresaValidator;

    public ActualizarModulosEmpresaUseCaseImpl(
            EmpresaRepository empresaRepository,
            EmpresaModuloRepository empresaModuloRepository,
            EmpresaValidator empresaValidator) {
        this.empresaRepository = empresaRepository;
        this.empresaModuloRepository = empresaModuloRepository;
        this.empresaValidator = empresaValidator;
    }

    @Override
    @Transactional
    public String execute(UUID idempresa, List<String> modulos) {
        try {
            empresaValidator.validarModulos(modulos);

            EmpresaEntity empresaEntity = empresaRepository.findById(idempresa)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una empresa con id: " + idempresa,
                            "La empresa indicada no existe"
                    ));

            empresaModuloRepository.deleteByEmpresaIdempresa(idempresa);
            // Hibernate agrupa el flush por tipo de operación (todos los INSERT
            // antes que los DELETE) sin importar el orden en que se llamen aquí,
            // así que sin este flush explícito, reinsertar un módulo que ya
            // tenía la empresa choca con uk_empresa_modulo_empresa_modulo porque
            // el DELETE de arriba todavía no se ha aplicado en la base de datos.
            empresaModuloRepository.flush();
            for (String modulo : modulos) {
                EmpresaModuloEntity moduloEntity = new EmpresaModuloEntity();
                moduloEntity.setEmpresa(empresaEntity);
                moduloEntity.setModulo(modulo);
                empresaModuloRepository.save(moduloEntity);
            }

            return "Módulos de " + empresaEntity.getNombre() + " actualizados exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado actualizando módulos de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar los módulos de la empresa");
        }
    }
}
