package com.helmer.inventario.InventarioApi.controller.pedido;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.facade.pedido.RegistrarPedidoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/pedido")
public class RegistrarPedidoController {

    private final RegistrarPedidoUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public RegistrarPedidoController(RegistrarPedidoUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Pedidos"})
    @PostMapping
    public ResponseEntity<Response<PedidoDTO>> execute(@Valid @RequestBody PedidoDTO dto) {
        final Response<PedidoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            // Un CLIENTE nunca puede pedir a nombre de otra finca: se ignora
            // cualquier idcliente que envíe y se fuerza al de su propio token.
            dto.setIdcliente(contextoUsuarioActual.idclienteEfectivo(dto.getIdcliente()));
            // Un CLIENTE tampoco puede crear una reserva interna (sin cliente,
            // a cargo de un empleado): ese campo es exclusivo de ADMIN/USUARIO.
            if (contextoUsuarioActual.esCliente()) {
                dto.setIdempleado(null);
            }
            // idempresa nunca lo envía el llamador: siempre la resuelve el
            // servidor a partir del token, igual que idcliente arriba — la
            // usa el caso de uso solo cuando el pedido no tiene cliente.
            dto.setIdempresa(contextoUsuarioActual.idempresaEfectiva());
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
