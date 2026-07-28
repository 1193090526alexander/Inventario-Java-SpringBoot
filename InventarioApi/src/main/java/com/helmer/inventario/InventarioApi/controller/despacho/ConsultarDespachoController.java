package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.DespachoDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.despacho.DespachoDtoMapper;
import com.helmer.inventario.usecase.despacho.ConsultarDespachoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/Api/v1/despacho")
public class ConsultarDespachoController {

    private final ConsultarDespachoUseCase consultarDespachoUseCase;
    private final DespachoDtoMapper despachoDtoMapper;

    public ConsultarDespachoController(ConsultarDespachoUseCase consultarDespachoUseCase, DespachoDtoMapper despachoDtoMapper) {
        this.consultarDespachoUseCase = consultarDespachoUseCase;
        this.despachoDtoMapper = despachoDtoMapper;
    }

    @RequiereModulo({"Despachos"})
    @GetMapping("/{idespacho}")
    public ResponseEntity<Response<DespachoDTO>> execute(@PathVariable String idespacho) {
        final Response<DespachoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(List.of(despachoDtoMapper.toDto(consultarDespachoUseCase.execute(idespacho))));
            response.addSuccesMessage("Despacho consultado exitosamente");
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
