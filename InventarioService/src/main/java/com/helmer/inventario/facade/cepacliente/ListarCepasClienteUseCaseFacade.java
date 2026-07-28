package com.helmer.inventario.facade.cepacliente;

import com.helmer.inventario.CepaDTO;

import java.util.List;
import java.util.UUID;

public interface ListarCepasClienteUseCaseFacade {

    List<CepaDTO> execute(UUID idcliente);
}
