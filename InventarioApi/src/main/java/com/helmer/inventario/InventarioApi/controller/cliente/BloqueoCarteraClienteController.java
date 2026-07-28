package com.helmer.inventario.InventarioApi.controller.cliente;

import jakarta.validation.Valid;
import com.helmer.inventario.EstadoBloqueoCarteraDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.cliente.BloqueoCarteraClienteUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("Api/v1/cliente")
public class BloqueoCarteraClienteController {

    private final BloqueoCarteraClienteUseCaseFacade facade;

    public BloqueoCarteraClienteController(BloqueoCarteraClienteUseCaseFacade facade) {
        this.facade = facade;
    }

    @RequiereModulo({"Clientes"})
    @PatchMapping("/{idcliente}/bloqueocartera")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAEmpresaDelCliente(#idcliente)")
    public ResponseEntity<Response<EstadoBloqueoCarteraDTO>> execute(@PathVariable UUID idcliente, @Valid @RequestBody EstadoBloqueoCarteraDTO dto) {
        final Response<EstadoBloqueoCarteraDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            dto.setIdcliente(idcliente);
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
