package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.mapper.pedido.PedidoDtoMapper;
import com.helmer.inventario.usecase.despacho.ListarPedidosDespachablesUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/despacho/pedidos-despachables")
public class ListarPedidosDespachablesController {

    private final ListarPedidosDespachablesUseCase listarPedidosDespachablesUseCase;
    private final PedidoDtoMapper pedidoDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarPedidosDespachablesController(
            ListarPedidosDespachablesUseCase listarPedidosDespachablesUseCase,
            PedidoDtoMapper pedidoDtoMapper,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.listarPedidosDespachablesUseCase = listarPedidosDespachablesUseCase;
        this.pedidoDtoMapper = pedidoDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @GetMapping
    public ResponseEntity<Response<PedidoDTO>> execute() {
        final Response<PedidoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarPedidosDespachablesUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream()
                    .map(pedidoDtoMapper::toDto)
                    .toList());
            response.addSuccesMessage("Pedidos despachables consultados exitosamente");
        } catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(mensajeError(exception));
        } catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage("No se pudo procesar la solicitud, por favor intente nuevamente");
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
