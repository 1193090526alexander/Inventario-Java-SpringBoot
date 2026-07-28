package com.helmer.inventario.InventarioApi.controller.demanda;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.RegistrarProduccionDTO;
import com.helmer.inventario.domain.ItemProduccionComando;
import com.helmer.inventario.domain.RegistrarProduccionComando;
import com.helmer.inventario.usecase.produccion.RegistrarProduccionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/demanda")
public class RegistrarProduccionController {

    private final RegistrarProduccionUseCase registrarProduccionUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public RegistrarProduccionController(RegistrarProduccionUseCase registrarProduccionUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.registrarProduccionUseCase = registrarProduccionUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Demanda"})
    @PostMapping("/produccion")
    public ResponseEntity<Response<String>> execute(@Valid @RequestBody RegistrarProduccionDTO dto) {
        final Response<String> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            RegistrarProduccionComando comando = RegistrarProduccionComando.de(
                    contextoUsuarioActual.idempresaEfectiva(),
                    dto.getIdcepa(),
                    dto.getItems().stream()
                            .map(item -> ItemProduccionComando.de(item.getIddetalle(), item.getCantidad()))
                            .toList(),
                    dto.getIdprofesional()
            );
            String mensaje = registrarProduccionUseCase.execute(comando);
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
