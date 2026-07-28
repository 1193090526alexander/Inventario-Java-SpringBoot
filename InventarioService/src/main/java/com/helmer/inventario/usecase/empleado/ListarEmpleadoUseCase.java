package com.helmer.inventario.usecase.empleado;

import com.helmer.inventario.domain.EmpleadoResumenDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEmpleadoUseCase {

    List<EmpleadoResumenDomain> execute(UUID idempresa);
}
