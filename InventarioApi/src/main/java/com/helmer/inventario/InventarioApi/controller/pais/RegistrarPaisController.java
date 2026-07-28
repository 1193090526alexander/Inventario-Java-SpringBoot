package com.helmer.inventario.InventarioApi.controller.pais;

import jakarta.validation.Valid;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.PaisDTO;
import com.helmer.inventario.facade.pais.RegistrarPaisUseCaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("Api/v1/pais")
public class RegistrarPaisController {


    private final RegistrarPaisUseCaseFacade facade;

    public RegistrarPaisController(RegistrarPaisUseCaseFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    public ResponseEntity<Response<PaisDTO>> Execute(@Valid @RequestBody PaisDTO dto) {
        final Response<PaisDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            facade.execute(dto);
            response.addSuccesMessage("Pais registrado exitosamente");
        }catch (final InventoryCustomException exception) {
            httpStatus = HttpStatus.BAD_REQUEST;
            if (exception.isTechnicalException()) {
                response.addErrorMessage(exception.getMessage());
            }else{
                response.addErrorMessage(exception.getMessage());
            }
        }
        catch (final Exception exception) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            response.addFatalMessage("Ocurrio un error del servidor, intente nuevamente");
        }
        return new ResponseEntity<>(response, httpStatus);
    }
}
