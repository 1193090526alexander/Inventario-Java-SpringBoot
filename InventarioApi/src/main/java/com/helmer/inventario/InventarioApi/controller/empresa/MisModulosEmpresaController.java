package com.helmer.inventario.InventarioApi.controller.empresa;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.empresa.MisModulosEmpresaUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Self-service: cualquier usuario autenticado (ADMIN/USUARIO/CLIENTE de una
 * empresa) consulta los módulos habilitados de SU PROPIA empresa — nunca de
 * otra, el idempresa sale del token, nunca de un parámetro. Si el token no
 * trae idempresa (cuentas creadas antes de esta funcionalidad), devuelve
 * lista vacía; el frontend no llama este endpoint en ese caso.
 */
@RestController
@RequestMapping("/Api/v1/empresa")
public class MisModulosEmpresaController {

    private final MisModulosEmpresaUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public MisModulosEmpresaController(MisModulosEmpresaUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @GetMapping("/mis-modulos")
    public ResponseEntity<Response<String>> execute() {
        Response<String> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(contextoUsuarioActual.idempresaDelToken()));
            response.addSuccesMessage("Módulos consultados correctamente");
        } catch (InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(exception.getMessage());
        } catch (Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage(exception.getMessage());
        }
        return new ResponseEntity<>(response, httpStatus);
    }
}
