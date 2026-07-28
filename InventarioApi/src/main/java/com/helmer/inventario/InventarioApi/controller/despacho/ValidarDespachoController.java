package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.ValidarDespachoDTO;
import com.helmer.inventario.domain.ValidarDespachoComando;
import com.helmer.inventario.usecase.despacho.ValidarDespachoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho")
public class ValidarDespachoController {

    private final ValidarDespachoUseCase validarDespachoUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ValidarDespachoController(ValidarDespachoUseCase validarDespachoUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.validarDespachoUseCase = validarDespachoUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PatchMapping("/{idespacho}/validar")
    public ResponseEntity<Response<ValidarDespachoDTO>> execute(@PathVariable String idespacho, @RequestBody ValidarDespachoDTO dto) {
        final Response<ValidarDespachoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            ValidarDespachoComando comando = ValidarDespachoComando.de(
                    idespacho, contextoUsuarioActual.nombreUsuarioActual(), dto.isAprobado(), dto.getObservaciones());
            String mensaje = validarDespachoUseCase.execute(comando);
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
