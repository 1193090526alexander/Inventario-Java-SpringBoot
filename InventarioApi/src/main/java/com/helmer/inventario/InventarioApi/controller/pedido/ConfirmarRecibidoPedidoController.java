package com.helmer.inventario.InventarioApi.controller.pedido;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.usecase.despacho.ConfirmarRecibidoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/pedido")
public class ConfirmarRecibidoPedidoController {

    private final ConfirmarRecibidoUseCase confirmarRecibidoUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ConfirmarRecibidoPedidoController(ConfirmarRecibidoUseCase confirmarRecibidoUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.confirmarRecibidoUseCase = confirmarRecibidoUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Pedidos"})
    @PatchMapping("/{idpedido}/confirmar-recibido")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAFincaDelPedido(#idpedido)")
    public ResponseEntity<Response<Object>> execute(@PathVariable String idpedido) {
        final Response<Object> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = confirmarRecibidoUseCase.execute(idpedido, contextoUsuarioActual.nombreUsuarioActual());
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
