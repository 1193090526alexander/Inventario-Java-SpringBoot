package com.helmer.inventario.InventarioApi.controller.produccion;

import jakarta.validation.Valid;
import com.helmer.inventario.CambioEstadoProduccionDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.domain.CambioEstadoProduccionComando;
import com.helmer.inventario.usecase.produccion.AvanzarEstadoProduccionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/produccion")
public class AvanzarEstadoProduccionController {

    private final AvanzarEstadoProduccionUseCase avanzarEstadoProduccionUseCase;

    public AvanzarEstadoProduccionController(AvanzarEstadoProduccionUseCase avanzarEstadoProduccionUseCase) {
        this.avanzarEstadoProduccionUseCase = avanzarEstadoProduccionUseCase;
    }

    @RequiereModulo({"Producción"})
    @PatchMapping("/{idop}/estado")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAEmpresaDeLaProduccion(#idop)")
    public ResponseEntity<Response<String>> execute(@PathVariable String idop, @Valid @RequestBody CambioEstadoProduccionDTO dto) {
        final Response<String> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            CambioEstadoProduccionComando comando = CambioEstadoProduccionComando.de(
                    idop, dto.getNombreEstado(), dto.getFechavencimiento(), dto.getIdestadoprocesoproduccion(), dto.getIdmetodoproduccion());
            String mensaje = avanzarEstadoProduccionUseCase.execute(comando);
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
