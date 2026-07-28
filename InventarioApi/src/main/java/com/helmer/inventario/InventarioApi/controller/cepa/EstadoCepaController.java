package com.helmer.inventario.InventarioApi.controller.cepa;

import jakarta.validation.Valid;
import com.helmer.inventario.EstadoCepaDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.cepa.EstadoCepaUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/cepa")
public class EstadoCepaController {

    private final EstadoCepaUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public EstadoCepaController(EstadoCepaUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Catálogo"})
    @PatchMapping("/{idcepa}/estado")
    public ResponseEntity<Response<EstadoCepaDTO>> execute(@PathVariable String idcepa, @Valid @RequestBody EstadoCepaDTO dto) {
        final Response<EstadoCepaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            dto.setIdcepa(idcepa);
            String mensaje = facade.execute(dto, contextoUsuarioActual.idempresaEfectiva());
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
