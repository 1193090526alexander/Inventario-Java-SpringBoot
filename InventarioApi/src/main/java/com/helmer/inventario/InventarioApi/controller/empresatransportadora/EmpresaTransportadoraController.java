package com.helmer.inventario.InventarioApi.controller.empresatransportadora;

import jakarta.validation.Valid;
import com.helmer.inventario.EmpresaTransportadoraDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.mapper.empresatransportadora.EmpresaTransportadoraDtoMapper;
import com.helmer.inventario.usecase.empresatransportadora.ListarEmpresaTransportadoraUseCase;
import com.helmer.inventario.usecase.empresatransportadora.RegistrarEmpresaTransportadoraUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/empresatransportadora")
public class EmpresaTransportadoraController {

    private final RegistrarEmpresaTransportadoraUseCase registrarEmpresaTransportadoraUseCase;
    private final ListarEmpresaTransportadoraUseCase listarEmpresaTransportadoraUseCase;
    private final EmpresaTransportadoraDtoMapper empresaTransportadoraDtoMapper;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public EmpresaTransportadoraController(
            RegistrarEmpresaTransportadoraUseCase registrarEmpresaTransportadoraUseCase,
            ListarEmpresaTransportadoraUseCase listarEmpresaTransportadoraUseCase,
            EmpresaTransportadoraDtoMapper empresaTransportadoraDtoMapper,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.registrarEmpresaTransportadoraUseCase = registrarEmpresaTransportadoraUseCase;
        this.listarEmpresaTransportadoraUseCase = listarEmpresaTransportadoraUseCase;
        this.empresaTransportadoraDtoMapper = empresaTransportadoraDtoMapper;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Despachos"})
    @GetMapping
    public ResponseEntity<Response<EmpresaTransportadoraDTO>> listar() {
        final Response<EmpresaTransportadoraDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarEmpresaTransportadoraUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream()
                    .map(empresaTransportadoraDtoMapper::toDto)
                    .toList());
            response.addSuccesMessage("Transportadoras consultadas exitosamente");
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
    @PostMapping
    public ResponseEntity<Response<EmpresaTransportadoraDTO>> registrar(@Valid @RequestBody EmpresaTransportadoraDTO dto) {
        final Response<EmpresaTransportadoraDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = registrarEmpresaTransportadoraUseCase.execute(
                    empresaTransportadoraDtoMapper.toDomain(dto), contextoUsuarioActual.idempresaEfectiva());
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
