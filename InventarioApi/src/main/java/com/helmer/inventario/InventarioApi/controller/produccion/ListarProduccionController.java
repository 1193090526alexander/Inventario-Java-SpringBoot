package com.helmer.inventario.InventarioApi.controller.produccion;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.ProduccionDTO;
import com.helmer.inventario.mapper.produccion.ProduccionDtoMapper;
import com.helmer.inventario.usecase.produccion.ListarProduccionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/produccion")
public class ListarProduccionController {

    private final ListarProduccionUseCase listarProduccionUseCase;
    private final ProduccionDtoMapper produccionDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarProduccionController(ListarProduccionUseCase listarProduccionUseCase, ProduccionDtoMapper produccionDtoMapper, ContextoUsuarioActual contextoUsuarioActual) {
        this.listarProduccionUseCase = listarProduccionUseCase;
        this.produccionDtoMapper = produccionDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Producción"})
    @GetMapping
    public ResponseEntity<Response<ProduccionDTO>> execute() {
        final Response<ProduccionDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarProduccionUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream().map(produccionDtoMapper::toDto).toList());
            response.addSuccesMessage("Producciones consultadas exitosamente");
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
