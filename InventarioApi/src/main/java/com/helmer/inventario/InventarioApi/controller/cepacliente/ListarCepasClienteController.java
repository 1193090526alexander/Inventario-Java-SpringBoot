package com.helmer.inventario.InventarioApi.controller.cepacliente;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.cepacliente.ListarCepasClienteUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/Api/v1/cepacliente")
public class ListarCepasClienteController {

    private final ListarCepasClienteUseCaseFacade facade;

    public ListarCepasClienteController(ListarCepasClienteUseCaseFacade facade) {
        this.facade = facade;
    }

    @RequiereModulo({"Clientes"})
    @GetMapping("/cliente/{idcliente}")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAFinca(#idcliente) and @contextoUsuarioActual.puedeAccederAEmpresaDelCliente(#idcliente)")
    public ResponseEntity<Response<CepaDTO>> execute(@PathVariable UUID idcliente) {
        final Response<CepaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(idcliente));
            response.addSuccesMessage("Cepas del cliente consultadas exitosamente");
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
