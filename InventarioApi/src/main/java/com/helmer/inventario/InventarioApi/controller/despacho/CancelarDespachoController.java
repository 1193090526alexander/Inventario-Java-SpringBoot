package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.ValidarDespachoDTO;
import com.helmer.inventario.usecase.despacho.CancelarDespachoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho")
public class CancelarDespachoController {

    private final CancelarDespachoUseCase cancelarDespachoUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public CancelarDespachoController(CancelarDespachoUseCase cancelarDespachoUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.cancelarDespachoUseCase = cancelarDespachoUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PatchMapping("/{idespacho}/cancelar")
    public ResponseEntity<Response<ValidarDespachoDTO>> execute(@PathVariable String idespacho, @RequestBody(required = false) ValidarDespachoDTO dto) {
        final Response<ValidarDespachoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String observaciones = dto == null ? null : dto.getObservaciones();
            String mensaje = cancelarDespachoUseCase.execute(idespacho, contextoUsuarioActual.nombreUsuarioActual(), observaciones);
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
