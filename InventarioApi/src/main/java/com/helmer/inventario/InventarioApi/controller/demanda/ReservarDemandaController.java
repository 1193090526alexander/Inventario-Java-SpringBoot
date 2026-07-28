package com.helmer.inventario.InventarioApi.controller.demanda;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.ItemReservaDTO;
import com.helmer.inventario.ReservarKardexDTO;
import com.helmer.inventario.domain.ItemReservaComando;
import com.helmer.inventario.domain.ReservarKardexComando;
import com.helmer.inventario.usecase.demanda.ReservarDemandaUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/demanda")
public class ReservarDemandaController {

    private final ReservarDemandaUseCase reservarDemandaUseCase;

    public ReservarDemandaController(ReservarDemandaUseCase reservarDemandaUseCase) {
        this.reservarDemandaUseCase = reservarDemandaUseCase;
    }

    @RequiereModulo({"Demanda"})
    @PostMapping("/reservar")
    public ResponseEntity<Response<String>> execute(@Valid @RequestBody ReservarKardexDTO dto) {
        final Response<String> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            ReservarKardexComando comando = ReservarKardexComando.de(
                    dto.getItems().stream()
                            .map(this::aComando)
                            .toList()
            );
            String mensaje = reservarDemandaUseCase.execute(comando);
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

    private ItemReservaComando aComando(ItemReservaDTO item) {
        return ItemReservaComando.de(item.getIdkardex(), item.getIddetalle(), item.getCantidad());
    }

    private String mensajeError(InventoryCustomException exception) {
        String mensaje = exception.getUserMessage();
        return (mensaje == null || mensaje.isBlank())
                ? "No se pudo procesar la solicitud, por favor intente nuevamente"
                : mensaje;
    }
}
