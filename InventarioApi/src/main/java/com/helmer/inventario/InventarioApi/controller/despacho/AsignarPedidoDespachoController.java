package com.helmer.inventario.InventarioApi.controller.despacho;

import jakarta.validation.Valid;
import com.helmer.inventario.AsignarPedidoDespachoDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.usecase.despacho.AsignarPedidoADespachoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho")
public class AsignarPedidoDespachoController {

    private final AsignarPedidoADespachoUseCase asignarPedidoADespachoUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public AsignarPedidoDespachoController(AsignarPedidoADespachoUseCase asignarPedidoADespachoUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.asignarPedidoADespachoUseCase = asignarPedidoADespachoUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PostMapping("/{idespacho}/pedido")
    public ResponseEntity<Response<AsignarPedidoDespachoDTO>> execute(@PathVariable String idespacho, @Valid @RequestBody AsignarPedidoDespachoDTO dto) {
        final Response<AsignarPedidoDespachoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = asignarPedidoADespachoUseCase.execute(idespacho, dto.getIdpedido(), contextoUsuarioActual.nombreUsuarioActual());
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
