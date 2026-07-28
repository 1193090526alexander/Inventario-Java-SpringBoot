package com.helmer.inventario.InventarioApi.controller.empleado;

import com.helmer.inventario.EmpleadoResumenDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventarioApi.security.ContextoUsuarioActual;
import com.helmer.inventario.InventarioApi.security.RequiereModulo;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.empleado.ListarEmpleadoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Api/v1/empleado")
public class ListarEmpleadoController {

    private final ListarEmpleadoUseCaseFacade facade;
    private final ContextoUsuarioActual contextoUsuarioActual;

    public ListarEmpleadoController(ListarEmpleadoUseCaseFacade facade, ContextoUsuarioActual contextoUsuarioActual) {
        this.facade = facade;
        this.contextoUsuarioActual = contextoUsuarioActual;
    }

    @RequiereModulo({"Empresa"})
    @GetMapping
    public ResponseEntity<Response<EmpleadoResumenDTO>> execute() {
        final Response<EmpleadoResumenDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(contextoUsuarioActual.idempresaEfectiva()));
            response.addSuccesMessage("Empleados consultados exitosamente");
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
