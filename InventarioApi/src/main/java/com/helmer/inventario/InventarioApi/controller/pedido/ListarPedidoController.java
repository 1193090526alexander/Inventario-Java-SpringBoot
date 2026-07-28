package com.helmer.inventario.InventarioApi.controller.pedido;

import com.helmer.inventario.FiltroPedidoDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.facade.pedido.ListarPedidoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sin filtros, ADMIN/USUARIO ven todos los pedidos de todos los clientes;
 * CLIENTE ve por defecto (sin tener que buscar nada) solo los de su propia
 * finca, porque el idcliente que mande siempre se sobreescribe con el de su
 * token. Los demás filtros (idpedido, idcepa, idespecie) son opcionales y se
 * pueden combinar entre sí y con idcliente.
 */
@RestController
@RequestMapping("/Api/v1/pedido")
public class ListarPedidoController {

    private final ListarPedidoUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarPedidoController(ListarPedidoUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Pedidos"})
    @GetMapping
    public ResponseEntity<Response<PedidoDTO>> execute(
            @RequestParam(required = false) UUID idcliente,
            @RequestParam(required = false) String idpedido,
            @RequestParam(required = false) String idcepa,
            @RequestParam(required = false) UUID idespecie) {
        final Response<PedidoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            FiltroPedidoDTO filtro = new FiltroPedidoDTO();
            filtro.setIdcliente(contextoUsuarioActual.idclienteEfectivo(idcliente));
            filtro.setIdpedido(idpedido);
            filtro.setIdcepa(idcepa);
            filtro.setIdespecie(idespecie);
            filtro.setIdempresa(contextoUsuarioActual.idempresaEfectiva());

            response.setData(facade.execute(filtro));
            response.addSuccesMessage("Pedidos consultados exitosamente");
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
