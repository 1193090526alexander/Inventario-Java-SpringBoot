package com.helmer.inventario.InventarioApi.controller.departamento;

import com.helmer.inventario.DepartamentoDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.departamento.ListarDepartamentoUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/Api/v1/departamento")
public class ListarDepartamentosController {

    private final ListarDepartamentoUseCaseFacade facade;

    public ListarDepartamentosController(ListarDepartamentoUseCaseFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public ResponseEntity<Response<DepartamentoDTO>> execute(){
        Response<DepartamentoDTO> response  = new  Response<>();
        HttpStatus httpStatus =  HttpStatus.OK;
        try {
            response.setData(facade.execute(Optional.empty()));
            response.addSuccesMessage("Departamentos consultados exitosamente");
        }catch (InventoryCustomException exception){
            httpStatus = HttpStatus.BAD_REQUEST;
            response.addErrorMessage(exception.getMessage());
        }catch (Exception exception){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addErrorMessage(exception.getMessage());
        }
        return new ResponseEntity<>(response, httpStatus);
    }
}
