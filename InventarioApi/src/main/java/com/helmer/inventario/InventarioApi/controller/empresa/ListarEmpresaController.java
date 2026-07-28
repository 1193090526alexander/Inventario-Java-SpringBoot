package com.helmer.inventario.InventarioApi.controller.empresa;

import com.helmer.inventario.EmpresaDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.empresa.ListarEmpresaUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/Api/v1/empresa")
public class ListarEmpresaController {

    private final ListarEmpresaUseCaseFacade facade;

    public ListarEmpresaController(ListarEmpresaUseCaseFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public ResponseEntity<Response<EmpresaDTO>> execute() {
        Response<EmpresaDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(Optional.empty()));
            response.addSuccesMessage("Empresas listadas correctamente");
        } catch (InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(exception.getMessage());
        } catch (Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage(exception.getMessage());
        }
        return new ResponseEntity<>(response, httpStatus);
    }
}
