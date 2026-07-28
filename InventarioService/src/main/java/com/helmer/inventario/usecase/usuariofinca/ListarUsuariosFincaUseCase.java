package com.helmer.inventario.usecase.usuariofinca;

import com.helmer.inventario.domain.UsuarioFincaResumenDomain;

import java.util.List;
import java.util.UUID;

public interface ListarUsuariosFincaUseCase {

    List<UsuarioFincaResumenDomain> execute(UUID idcliente);
}
