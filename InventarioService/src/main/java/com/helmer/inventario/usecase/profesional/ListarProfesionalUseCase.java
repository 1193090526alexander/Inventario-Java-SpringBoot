package com.helmer.inventario.usecase.profesional;

import com.helmer.inventario.domain.ProfesionalDomain;

import java.util.List;
import java.util.UUID;

public interface ListarProfesionalUseCase {

    List<ProfesionalDomain> execute(UUID idempresa);
}
