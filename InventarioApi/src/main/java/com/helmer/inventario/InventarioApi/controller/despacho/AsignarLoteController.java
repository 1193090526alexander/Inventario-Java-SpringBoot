package com.helmer.inventario.InventarioApi.controller.despacho;

import jakarta.validation.Valid;
import com.helmer.inventario.AsignarLoteDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.domain.AsignarLoteComando;
import com.helmer.inventario.usecase.despacho.AsignarLoteADetalleUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho")
public class AsignarLoteController {

    private final AsignarLoteADetalleUseCase asignarLoteADetalleUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public AsignarLoteController(AsignarLoteADetalleUseCase asignarLoteADetalleUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.asignarLoteADetalleUseCase = asignarLoteADetalleUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PostMapping("/{idespacho}/lote")
    public ResponseEntity<Response<AsignarLoteDTO>> execute(@PathVariable String idespacho, @Valid @RequestBody AsignarLoteDTO dto) {
        final Response<AsignarLoteDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            AsignarLoteComando comando = AsignarLoteComando.de(
                    idespacho, dto.getIddetalledespacho(), dto.getIdkardex(), dto.getCantidadasignada(), contextoUsuarioActual.nombreUsuarioActual());
            String mensaje = asignarLoteADetalleUseCase.execute(comando);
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
