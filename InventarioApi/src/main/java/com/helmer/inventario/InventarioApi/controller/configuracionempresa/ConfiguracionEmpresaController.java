package com.helmer.inventario.InventarioApi.controller.configuracionempresa;

import jakarta.validation.Valid;
import com.helmer.inventario.ConfiguracionEmpresaDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.domain.ConfiguracionEmpresaDomain;
import com.helmer.inventario.usecase.configuracionempresa.ActualizarConfiguracionEmpresaUseCase;
import com.helmer.inventario.usecase.configuracionempresa.ConsultarConfiguracionEmpresaUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/configuracionempresa")
public class ConfiguracionEmpresaController {

    private final ConsultarConfiguracionEmpresaUseCase consultarConfiguracionEmpresaUseCase;
    private final ActualizarConfiguracionEmpresaUseCase actualizarConfiguracionEmpresaUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ConfiguracionEmpresaController(
            ConsultarConfiguracionEmpresaUseCase consultarConfiguracionEmpresaUseCase,
            ActualizarConfiguracionEmpresaUseCase actualizarConfiguracionEmpresaUseCase,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.consultarConfiguracionEmpresaUseCase = consultarConfiguracionEmpresaUseCase;
        this.actualizarConfiguracionEmpresaUseCase = actualizarConfiguracionEmpresaUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Empresa"})
    @GetMapping
    public ResponseEntity<Response<ConfiguracionEmpresaDTO>> consultar() {
        final Response<ConfiguracionEmpresaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            ConfiguracionEmpresaDomain domain = consultarConfiguracionEmpresaUseCase.execute(contextoUsuarioActual.idempresaEfectiva());
            ConfiguracionEmpresaDTO dto = new ConfiguracionEmpresaDTO();
            dto.setLitrosporlote(domain.getLitrosporlote());
            dto.setNombreempresa(domain.getNombreempresa());
            dto.setLogo(domain.getLogo());
            dto.setColor(domain.getColor());
            dto.setCorreo(domain.getCorreo());
            dto.setTelefono(domain.getTelefono());
            dto.setDireccion(domain.getDireccion());
            dto.setNit(domain.getNit());
            dto.setDescripcion(domain.getDescripcion());
            response.setData(java.util.List.of(dto));
            response.addSuccesMessage("Configuración de la empresa consultada exitosamente");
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
    @PutMapping
    public ResponseEntity<Response<ConfiguracionEmpresaDTO>> actualizar(@Valid @RequestBody ConfiguracionEmpresaDTO dto) {
        final Response<ConfiguracionEmpresaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            String mensaje = actualizarConfiguracionEmpresaUseCase.execute(new ConfiguracionEmpresaDomain(
                    dto.getLitrosporlote(),
                    dto.getNombreempresa(),
                    dto.getLogo(),
                    dto.getColor(),
                    dto.getCorreo(),
                    dto.getTelefono(),
                    dto.getDireccion(),
                    dto.getNit(),
                    dto.getDescripcion()
            ), contextoUsuarioActual.idempresaEfectiva());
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
