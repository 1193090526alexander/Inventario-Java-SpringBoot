package com.helmer.inventario.InventarioApi.controller.despacho;

import com.helmer.inventario.DetalleDespachoLoteDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.despacho.DespachoDtoMapper;
import com.helmer.inventario.usecase.despacho.ListarLotesDisponiblesUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/Api/v1/despacho/detalle")
public class ListarLotesDisponiblesController {

    private final ListarLotesDisponiblesUseCase listarLotesDisponiblesUseCase;
    private final DespachoDtoMapper despachoDtoMapper;

    public ListarLotesDisponiblesController(ListarLotesDisponiblesUseCase listarLotesDisponiblesUseCase, DespachoDtoMapper despachoDtoMapper) {
        this.listarLotesDisponiblesUseCase = listarLotesDisponiblesUseCase;
        this.despachoDtoMapper = despachoDtoMapper;
    }

    @RequiereModulo({"Despachos"})
    @GetMapping("/{iddetalledespacho}/lotes-disponibles")
    public ResponseEntity<Response<DetalleDespachoLoteDTO>> execute(@PathVariable UUID iddetalledespacho) {
        final Response<DetalleDespachoLoteDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarLotesDisponiblesUseCase.execute(iddetalledespacho).stream()
                    .map(despachoDtoMapper::toDtoLote)
                    .toList());
            response.addSuccesMessage("Lotes disponibles consultados exitosamente");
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
