package com.helmer.inventario.facade.empleado;

import com.helmer.inventario.EmpleadoResumenDTO;

import java.util.List;
import java.util.UUID;

public interface ListarEmpleadoUseCaseFacade {

    List<EmpleadoResumenDTO> execute(UUID idempresa);
}
