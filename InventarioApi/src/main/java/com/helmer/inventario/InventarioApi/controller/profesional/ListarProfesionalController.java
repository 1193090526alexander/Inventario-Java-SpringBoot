package com.helmer.inventario.InventarioApi.controller.profesional;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.ProfesionalDTO;
import com.helmer.inventario.usecase.profesional.ListarProfesionalUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/profesional")
public class ListarProfesionalController {

    private final ListarProfesionalUseCase listarProfesionalUseCase;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarProfesionalController(ListarProfesionalUseCase listarProfesionalUseCase, ContextoUsuarioActual contextoUsuarioActual) {
        this.listarProfesionalUseCase = listarProfesionalUseCase;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @GetMapping
    public ResponseEntity<Response<ProfesionalDTO>> execute() {
        final Response<ProfesionalDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(listarProfesionalUseCase.execute(contextoUsuarioActual.idempresaEfectiva()).stream()
                    .map(p -> ProfesionalDTO.builder().id(p.getId()).nombreCompleto(p.getNombreCompleto()).correo(p.getCorreo()).build())
                    .toList());
            response.addSuccesMessage("Profesionales consultados exitosamente");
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
