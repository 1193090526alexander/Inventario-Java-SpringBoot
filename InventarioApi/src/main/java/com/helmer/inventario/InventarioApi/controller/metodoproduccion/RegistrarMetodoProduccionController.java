package com.helmer.inventario.InventarioApi.controller.metodoproduccion;

import jakarta.validation.Valid;
import com.helmer.inventario.MetodoProduccionDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.metodoproduccion.RegistrarMetodoProduccionUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/metodoproduccion")
public class RegistrarMetodoProduccionController {

    private final RegistrarMetodoProduccionUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public RegistrarMetodoProduccionController(RegistrarMetodoProduccionUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Empresa"})
    @PostMapping
    public ResponseEntity<Response<MetodoProduccionDTO>> execute(@Valid @RequestBody MetodoProduccionDTO dto) {
        final Response<MetodoProduccionDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = facade.execute(dto, contextoUsuarioActual.idempresaEfectiva());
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
