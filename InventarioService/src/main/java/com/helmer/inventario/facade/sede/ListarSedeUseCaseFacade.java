package com.helmer.inventario.facade.sede;

import com.helmer.inventario.SedeDTO;

import java.util.List;
import java.util.UUID;

public interface ListarSedeUseCaseFacade {

    List<SedeDTO> execute(UUID idcliente);
}
