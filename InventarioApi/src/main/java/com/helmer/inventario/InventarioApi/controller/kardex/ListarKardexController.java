package com.helmer.inventario.InventarioApi.controller.kardex;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.KardexDTO;
import com.helmer.inventario.mapper.kardex.KardexDtoMapper;
import com.helmer.inventario.usecase.kardex.ListarKardexUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/kardex")
public class ListarKardexController {

    private final ListarKardexUseCase listarKardexUseCase;
    private final KardexDtoMapper kardexDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarKardexController(ListarKardexUseCase listarKardexUseCase, KardexDtoMapper kardexDtoMapper, ContextoUsuarioActual contextoUsuarioActual) {
        this.listarKardexUseCase = listarKardexUseCase;
        this.kardexDtoMapper = kardexDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Kardex"})
    @GetMapping
    public ResponseEntity<Response<KardexDTO>> execute() {
        final Response<KardexDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarKardexUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream().map(kardexDtoMapper::toDto).toList());
            response.addSuccesMessage("Kardex consultado exitosamente");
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
