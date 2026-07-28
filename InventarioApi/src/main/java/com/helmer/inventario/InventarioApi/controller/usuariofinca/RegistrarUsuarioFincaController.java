package com.helmer.inventario.InventarioApi.controller.usuariofinca;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.UsuarioFincaDTO;
import com.helmer.inventario.facade.usuariofinca.RegistrarUsuarioFincaUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/usuariofinca")
public class RegistrarUsuarioFincaController {

    private final RegistrarUsuarioFincaUseCaseFacade facade;

    public RegistrarUsuarioFincaController(RegistrarUsuarioFincaUseCaseFacade facade) {
        this.facade = facade;
    }

    @RequiereModulo({"Clientes"})
    @PostMapping
    public ResponseEntity<Response<UsuarioFincaDTO>> execute(@Valid @RequestBody UsuarioFincaDTO dto) {
        final Response<UsuarioFincaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = facade.execute(dto);
            response.addSuccesMessage(mensaje);
        } catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(mensajeError(exception));
        } catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addFatalMessage("Ocurrio un error del servidor, intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);
    }

    private String mensajeError(InventoryCustomException exception) {
        String mensaje = exception.getUserMessage();
        return (mensaje == null || mensaje.isBlank())
                ? "No se pudo procesar la solicitud, por favor intente nuevamente"
                : mensaje;
    }
}
