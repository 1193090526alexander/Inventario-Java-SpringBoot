package com.helmer.inventario.InventarioApi.controller.tipocultivo;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.facade.tipocultivo.RegistrarTipoCultivoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/tipocultivo")
public class TipoCultivoController {

    private final RegistrarTipoCultivoUseCaseFacade facada;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public TipoCultivoController(RegistrarTipoCultivoUseCaseFacade facada, ContextoUsuarioActual contextoUsuarioActual) {
        this.facada = facada;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Clientes"})
    @PostMapping
    public ResponseEntity<Response<TipoCultivoDTO>> execute(@Valid @RequestBody TipoCultivoDTO dto) {
        Response<TipoCultivoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            facada.execute(dto, contextoUsuarioActual.idempresaEfectiva());
            response.addSuccesMessage("Tipo de cultivo registrado exitosamente");
        }catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            if (exception.isTechnicalException()) {
                response.addErrorMessage(exception.getMessage());
            }else{
                response.addErrorMessage(exception.getMessage());
            }
        }
        catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addFatalMessage("Ocurrio un error del servidor, intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);
    }
}
