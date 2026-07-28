package com.helmer.inventario.InventarioApi.controller.demanda;

import com.helmer.inventario.DemandaCepaDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.demanda.DemandaCepaDtoMapper;
import com.helmer.inventario.usecase.demanda.ConsultarDemandaUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/demanda")
public class ConsultarDemandaController {

    private final ConsultarDemandaUseCase consultarDemandaUseCase;
    private final DemandaCepaDtoMapper demandaCepaDtoMapper;

    public ConsultarDemandaController(ConsultarDemandaUseCase consultarDemandaUseCase, DemandaCepaDtoMapper demandaCepaDtoMapper) {
        this.consultarDemandaUseCase = consultarDemandaUseCase;
        this.demandaCepaDtoMapper = demandaCepaDtoMapper;
    }

    @RequiereModulo({"Demanda"})
    @GetMapping
    public ResponseEntity<Response<DemandaCepaDTO>> execute() {
        final Response<DemandaCepaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(consultarDemandaUseCase.execute().stream().map(demandaCepaDtoMapper::toDto).toList());
            response.addSuccesMessage("Demanda consultada exitosamente");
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
