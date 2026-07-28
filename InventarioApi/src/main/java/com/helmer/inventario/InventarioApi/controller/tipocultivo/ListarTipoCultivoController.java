package com.helmer.inventario.InventarioApi.controller.tipocultivo;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.facade.tipocultivo.ListarTipoCultivoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/tipocultivo")
public class ListarTipoCultivoController {

    private final ListarTipoCultivoUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarTipoCultivoController(ListarTipoCultivoUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Clientes"})
    @GetMapping
    public ResponseEntity<Response<TipoCultivoDTO>> execute(){
        Response<TipoCultivoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(contextoUsuarioActual.idempresaEfectiva()));
            response.addSuccesMessage("Paises listados correctamente");
        }catch (InventoryCustomException exception){
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(exception.getMessage());
        }catch (Exception exception){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage(exception.getMessage());
        }
        return new ResponseEntity<>(response, httpStatus);
    }

}
