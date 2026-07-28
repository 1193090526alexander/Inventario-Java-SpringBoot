package com.helmer.inventario.facade.usuariofinca;

import com.helmer.inventario.UsuarioFincaResumenDTO;

import java.util.List;
import java.util.UUID;

public interface ListarUsuariosFincaUseCaseFacade {

    List<UsuarioFincaResumenDTO> execute(UUID idcliente);
}
