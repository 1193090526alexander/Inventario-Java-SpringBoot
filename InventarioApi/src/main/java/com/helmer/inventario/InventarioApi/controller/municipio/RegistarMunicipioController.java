package com.helmer.inventario.InventarioApi.controller.municipio;

import jakarta.validation.Valid;

import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.facade.municipio.RegistrarMunicipioUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Api/v1/municipio")
public class RegistarMunicipioController {


    private final RegistrarMunicipioUseCaseFacade facade;

    public RegistarMunicipioController(RegistrarMunicipioUseCaseFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    public ResponseEntity<Response<MunicipioDTO>> execute(@Valid @RequestBody MunicipioDTO municipioDTO) {
        Response<MunicipioDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            facade.execute(municipioDTO);
            response.addSuccesMessage("Municipio registado con sucesso");
        }catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            if (exception.isTechnicalException()) {
                response.addErrorMessage(exception.getUserMessage());
            }else{
                response.addErrorMessage(exception.getUserMessage());
            }
        }
        catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addFatalMessage("Ocurrio un error del servidor, intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);

    }
}
