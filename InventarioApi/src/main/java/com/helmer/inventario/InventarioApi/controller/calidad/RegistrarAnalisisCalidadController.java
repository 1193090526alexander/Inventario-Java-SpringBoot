package com.helmer.inventario.InventarioApi.controller.calidad;

import jakarta.validation.Valid;
import com.helmer.inventario.RegistrarAnalisisCalidadDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.domain.RegistrarAnalisisCalidadComando;
import com.helmer.inventario.usecase.calidad.RegistrarAnalisisCalidadUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/produccion")
public class RegistrarAnalisisCalidadController {

    private final RegistrarAnalisisCalidadUseCase registrarAnalisisCalidadUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public RegistrarAnalisisCalidadController(
            RegistrarAnalisisCalidadUseCase registrarAnalisisCalidadUseCase,
            ContextoUsuarioActual contextoUsuarioActual) {
        this.registrarAnalisisCalidadUseCase = registrarAnalisisCalidadUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Calidad"})
    @PostMapping("/{idop}/calidad/analisis")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAEmpresaDeLaProduccion(#idop)")
    public ResponseEntity<Response<String>> execute(
            @PathVariable String idop, @Valid @RequestBody RegistrarAnalisisCalidadDTO dto) {
        final Response<String> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            RegistrarAnalisisCalidadComando comando = RegistrarAnalisisCalidadComando.de(
                    idop,
                    dto.getIdtipoanalisis(),
                    dto.getEsporasml(),
                    dto.getUfcml(),
                    dto.getDilucion(),
                    dto.getNcolonias(),
                    dto.getNcoloniasdilucion(),
                    dto.getPureza(),
                    dto.getObservacion(),
                    contextoUsuarioActual.nombreUsuarioActual()
            );
            String mensaje = registrarAnalisisCalidadUseCase.execute(comando);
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
