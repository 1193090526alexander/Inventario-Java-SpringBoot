package com.helmer.inventario.usecase.sede;

import com.helmer.inventario.ClienteEntity;

/**
 * Crea la sede principal por defecto de un cliente recién registrado. Se invoca
 * únicamente desde RegistrarClienteUseCase, nunca desde un controller.
 */
public interface RegistrarSedePrincipalUseCase {

    void execute(ClienteEntity clienteEntity);
}
