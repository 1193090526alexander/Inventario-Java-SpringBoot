package com.helmer.inventario.InventarioApi.controller.estadoprocesoproduccion;

import jakarta.validation.Valid;
import com.helmer.inventario.EstadoProcesoProduccionDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.estadoprocesoproduccion.EstadoProcesoProduccionDtoMapper;
import com.helmer.inventario.usecase.estadoprocesoproduccion.ListarEstadoProcesoProduccionUseCase;
import com.helmer.inventario.usecase.estadoprocesoproduccion.RegistrarEstadoProcesoProduccionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/estadoprocesoproduccion")
public class EstadoProcesoProduccionController {

    private final ListarEstadoProcesoProduccionUseCase listarEstadoProcesoProduccionUseCase;
    private final RegistrarEstadoProcesoProduccionUseCase registrarEstadoProcesoProduccionUseCase;
    private final EstadoProcesoProduccionDtoMapper estadoProcesoProduccionDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public EstadoProcesoProduccionController(
            ListarEstadoProcesoProduccionUseCase listarEstadoProcesoProduccionUseCase,
            RegistrarEstadoProcesoProduccionUseCase registrarEstadoProcesoProduccionUseCase,
            EstadoProcesoProduccionDtoMapper estadoProcesoProduccionDtoMapper,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.listarEstadoProcesoProduccionUseCase = listarEstadoProcesoProduccionUseCase;
        this.registrarEstadoProcesoProduccionUseCase = registrarEstadoProcesoProduccionUseCase;
        this.estadoProcesoProduccionDtoMapper = estadoProcesoProduccionDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Producción", "Empresa"})
    @GetMapping
    public ResponseEntity<Response<EstadoProcesoProduccionDTO>> listar() {
        final Response<EstadoProcesoProduccionDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarEstadoProcesoProduccionUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream()
                    .map(estadoProcesoProduccionDtoMapper::toDto)
                    .toList());
            response.addSuccesMessage("Fases de proceso consultadas exitosamente");
        } catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(mensajeError(exception));
        } catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage("No se pudo procesar la solicitud, por favor intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);
    }

    @RequiereModulo({"Empresa"})
    @PostMapping
    public ResponseEntity<Response<EstadoProcesoProduccionDTO>> registrar(@Valid @RequestBody EstadoProcesoProduccionDTO dto) {
        final Response<EstadoProcesoProduccionDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = registrarEstadoProcesoProduccionUseCase.execute(estadoProcesoProduccionDtoMapper.toDomain(dto), contextoUsuarioActual.idempresaEfectiva());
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
