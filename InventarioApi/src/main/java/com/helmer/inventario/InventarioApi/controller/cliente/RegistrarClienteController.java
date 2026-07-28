package com.helmer.inventario.InventarioApi.controller.cliente;

import jakarta.validation.Valid;
import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.cliente.RegistrarClienteUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/cliente")
public class RegistrarClienteController {

    private final RegistrarClienteUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public RegistrarClienteController(RegistrarClienteUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Clientes"})
    @PostMapping
    public ResponseEntity<Response<ClienteDTO>> execute(@Valid @RequestBody ClienteDTO dto) {
        final Response<ClienteDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            facade.execute(dto, contextoUsuarioActual.idempresaEfectiva());
            response.addSuccesMessage("Cliente registrado exitosamente");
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
