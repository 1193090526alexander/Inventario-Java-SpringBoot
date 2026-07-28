package com.helmer.inventario.InventarioApi.controller.empresatransportadora;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.SedeTransportadoraDTO;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraDtoMapper;
import com.helmer.inventario.usecase.empresatransportadora.ListarSedeTransportadoraUseCase;
import com.helmer.inventario.usecase.empresatransportadora.RegistrarSedeTransportadoraUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/Api/v1/empresatransportadora")
public class SedeTransportadoraController {

    private final RegistrarSedeTransportadoraUseCase registrarSedeTransportadoraUseCase;
    private final ListarSedeTransportadoraUseCase listarSedeTransportadoraUseCase;
    private final EmpresaTransportadoraDtoMapper empresaTransportadoraDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public SedeTransportadoraController(
            RegistrarSedeTransportadoraUseCase registrarSedeTransportadoraUseCase,
            ListarSedeTransportadoraUseCase listarSedeTransportadoraUseCase,
            EmpresaTransportadoraDtoMapper empresaTransportadoraDtoMapper,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.registrarSedeTransportadoraUseCase = registrarSedeTransportadoraUseCase;
        this.listarSedeTransportadoraUseCase = listarSedeTransportadoraUseCase;
        this.empresaTransportadoraDtoMapper = empresaTransportadoraDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @GetMapping("/{idempresatransportadora}/sede")
    public ResponseEntity<Response<SedeTransportadoraDTO>> listar(@PathVariable UUID idempresatransportadora) {
        final Response<SedeTransportadoraDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarSedeTransportadoraUseCase.execute(idempresatransportadora).stream()
                    .map(empresaTransportadoraDtoMapper::toDtoSede)
                    .toList());
            response.addSuccesMessage("Sedes de la transportadora consultadas exitosamente");
        } catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(mensajeError(exception));
        } catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage("No se pudo procesar la solicitud, por favor intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);
    }

    @RequiereModulo({"Despachos"})
    @PostMapping("/{idempresatransportadora}/sede")
    public ResponseEntity<Response<SedeTransportadoraDTO>> registrar(
            @PathVariable UUID idempresatransportadora, @Valid @RequestBody SedeTransportadoraDTO dto) {
        final Response<SedeTransportadoraDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            dto.setIdempresatransportadora(idempresatransportadora);
            String mensaje = registrarSedeTransportadoraUseCase.execute(
                    empresaTransportadoraDtoMapper.toDomainSede(dto), contextoUsuarioActual.idempresaEfectiva());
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
