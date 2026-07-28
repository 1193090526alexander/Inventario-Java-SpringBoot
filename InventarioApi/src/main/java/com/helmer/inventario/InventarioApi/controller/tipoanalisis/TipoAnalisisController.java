package com.helmer.inventario.InventarioApi.controller.tipoanalisis;

import jakarta.validation.Valid;
import com.helmer.inventario.TipoAnalisisDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.tipoanalisis.TipoAnalisisDtoMapper;
import com.helmer.inventario.usecase.tipoanalisis.ListarTipoAnalisisUseCase;
import com.helmer.inventario.usecase.tipoanalisis.RegistrarTipoAnalisisUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/tipoanalisis")
public class TipoAnalisisController {

    private final ListarTipoAnalisisUseCase listarTipoAnalisisUseCase;
    private final RegistrarTipoAnalisisUseCase registrarTipoAnalisisUseCase;
    private final TipoAnalisisDtoMapper tipoAnalisisDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public TipoAnalisisController(
            ListarTipoAnalisisUseCase listarTipoAnalisisUseCase,
            RegistrarTipoAnalisisUseCase registrarTipoAnalisisUseCase,
            TipoAnalisisDtoMapper tipoAnalisisDtoMapper,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.listarTipoAnalisisUseCase = listarTipoAnalisisUseCase;
        this.registrarTipoAnalisisUseCase = registrarTipoAnalisisUseCase;
        this.tipoAnalisisDtoMapper = tipoAnalisisDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Empresa", "Calidad"})
    @GetMapping
    public ResponseEntity<Response<TipoAnalisisDTO>> listar() {
        final Response<TipoAnalisisDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarTipoAnalisisUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream()
                    .map(tipoAnalisisDtoMapper::toDto)
                    .toList());
            response.addSuccesMessage("Tipos de análisis consultados exitosamente");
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
    public ResponseEntity<Response<TipoAnalisisDTO>> registrar(@Valid @RequestBody TipoAnalisisDTO dto) {
        final Response<TipoAnalisisDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = registrarTipoAnalisisUseCase.execute(tipoAnalisisDtoMapper.toDomain(dto), contextoUsuarioActual.idempresaEfectiva());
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
