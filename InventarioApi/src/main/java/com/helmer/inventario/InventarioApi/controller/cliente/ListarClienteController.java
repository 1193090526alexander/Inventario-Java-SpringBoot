package com.helmer.inventario.InventarioApi.controller.cliente;

import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.cliente.ListarClienteUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("Api/v1/cliente")
public class ListarClienteController {

    private final ListarClienteUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarClienteController(ListarClienteUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Clientes"})
    @GetMapping
    public ResponseEntity<Response<ClienteDTO>> execute() {
        Response<ClienteDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            List<ClienteDTO> clientes = facade.execute(contextoUsuarioActual.idempresaEfectiva());
            // Un CLIENTE (usuario de finca) solo puede ver su propia finca, nunca
            // el listado completo de clientes de otras fincas.
            if (contextoUsuarioActual.esCliente()) {
                clientes = clientes.stream()
                        .filter(c -> c.getIdcliente().equals(contextoUsuarioActual.idclienteDelToken()))
                        .toList();
            }
            response.setData(clientes);
            response.addSuccesMessage("Clientes consultados exitosamente");
        } catch (InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(mensajeError(exception));
        } catch (Exception exception) {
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
