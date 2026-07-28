package com.helmer.inventario.InventarioApi.controller.municipio;


import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.facade.municipio.ListarMunicipioUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/Api/v1/municipio")
public class ListarMunicipioController {

    private final ListarMunicipioUseCaseFacade facade;

    public ListarMunicipioController(ListarMunicipioUseCaseFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public ResponseEntity<Response<MunicipioDTO>> execute() {
        Response<MunicipioDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            response.setData(facade.execute(Optional.empty()));
            response.addSuccesMessage("Municipios listados correctamente");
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
