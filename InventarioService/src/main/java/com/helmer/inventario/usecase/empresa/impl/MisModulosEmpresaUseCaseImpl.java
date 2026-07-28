package com.helmer.inventario.usecase.empresa.impl;

import com.helmer.inventario.EmpresaModuloEntity;
import com.helmer.inventario.EmpresaModuloRepository;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.MisModulosEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Cuentas ADMIN/USUARIO que existían antes de esta funcionalidad no tienen
 * claim "idempresa" (nunca se les asignó una empresa) — para esas, idempresa
 * llega null y se devuelve lista vacía; el frontend, al no tener idempresa
 * en el token, no llama a este endpoint y sigue mostrando el menú completo
 * como siempre (ver AuthContext.tsx / AppLayout.tsx).
 */
@Service
public class MisModulosEmpresaUseCaseImpl implements MisModulosEmpresaUseCase {

    private final EmpresaModuloRepository empresaModuloRepository;

    public MisModulosEmpresaUseCaseImpl(EmpresaModuloRepository empresaModuloRepository) {
        this.empresaModuloRepository = empresaModuloRepository;
    }

    @Override
    public List<String> execute(UUID idempresa) {
        try {
            if (idempresa == null) {
                return List.of();
            }
            return empresaModuloRepository.findByEmpresaIdempresa(idempresa).stream()
                    .map(EmpresaModuloEntity::getModulo)
                    .toList();
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los módulos habilitados");
        }
    }
}
