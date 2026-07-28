package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.AsignarTransporteDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.domain.AsignarTransporteComando;
import com.helmer.inventario.usecase.despacho.AsignarTransporteUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho")
public class AsignarTransporteController {

    private final AsignarTransporteUseCase asignarTransporteUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public AsignarTransporteController(AsignarTransporteUseCase asignarTransporteUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.asignarTransporteUseCase = asignarTransporteUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PatchMapping("/{idespacho}/transporte")
    public ResponseEntity<Response<AsignarTransporteDTO>> execute(@PathVariable String idespacho, @Valid @RequestBody AsignarTransporteDTO dto) {
        final Response<AsignarTransporteDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            AsignarTransporteComando comando = AsignarTransporteComando.de(
                    idespacho,
                    dto.getIdempresatransportadora(),
                    dto.getIdsedetransportadora(),
                    dto.getDomiciliarionombre(),
                    dto.getGuiaenvio(),
                    contextoUsuarioActual.nombreUsuarioActual()
            );
            String mensaje = asignarTransporteUseCase.execute(comando);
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
