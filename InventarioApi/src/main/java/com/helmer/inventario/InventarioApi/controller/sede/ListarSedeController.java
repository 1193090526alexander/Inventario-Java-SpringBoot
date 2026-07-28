package com.helmer.inventario.InventarioApi.controller.sede;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.SedeDTO;
import com.helmer.inventario.facade.sede.ListarSedeUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/Api/v1/sede")
public class ListarSedeController {

    private final ListarSedeUseCaseFacade facade;

    public ListarSedeController(ListarSedeUseCaseFacade facade) {
        this.facade = facade;
    }

    /**
     * El aislamiento por finca se decide antes de entrar al método: si un
     * CLIENTE pide una finca que no es la suya, Spring Security corta la
     * petición y nunca llega aquí (ver GlobalExceptionHandler para la
     * respuesta 403). Antes esto era un if manual repetido en cada
     * controller "scoped a finca"; ahora es imposible olvidarlo sin que
     * falte la anotación, y falla cerrado (deniega) si algo sale mal.
     */
    @RequiereModulo({"Clientes"})
    @GetMapping("/cliente/{idcliente}")
    @PreAuthorize("@contextoUsuarioActual.puedeAccederAFinca(#idcliente) and @contextoUsuarioActual.puedeAccederAEmpresaDelCliente(#idcliente)")
    public ResponseEntity<Response<SedeDTO>> execute(@PathVariable UUID idcliente) {
        final Response<SedeDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(idcliente));
            response.addSuccesMessage("Sedes consultadas exitosamente");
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
