package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.MarcarEmpacadoDTO;
import com.helmer.inventario.usecase.despacho.MarcarDetalleEmpacadoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/Api/v1/despacho/detalle")
public class MarcarEmpacadoController {

    private final MarcarDetalleEmpacadoUseCase marcarDetalleEmpacadoUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public MarcarEmpacadoController(MarcarDetalleEmpacadoUseCase marcarDetalleEmpacadoUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.marcarDetalleEmpacadoUseCase = marcarDetalleEmpacadoUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @PatchMapping("/{iddetalledespacho}/empacado")
    public ResponseEntity<Response<MarcarEmpacadoDTO>> execute(@PathVariable UUID iddetalledespacho, @RequestBody MarcarEmpacadoDTO dto) {
        final Response<MarcarEmpacadoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = marcarDetalleEmpacadoUseCase.execute(iddetalledespacho, dto.isEmpacado(), contextoUsuarioActual.nombreUsuarioActual());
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
