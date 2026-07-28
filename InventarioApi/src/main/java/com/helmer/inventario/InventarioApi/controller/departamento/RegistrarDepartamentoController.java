package com.helmer.inventario.InventarioApi.controller.departamento;

import jakarta.validation.Valid;

import com.helmer.inventario.DepartamentoDTO;
import com.helmer.inventario.InventarioApi.response.Response;
import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.facade.departamento.RegistrarDepartamentoUseCaseFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("Api/v1/departamento")
public class RegistrarDepartamentoController {

    @Autowired
    private  RegistrarDepartamentoUseCaseFacade facade;

    @PostMapping
    public ResponseEntity<Response<DepartamentoDTO>> execute(@Valid @RequestBody DepartamentoDTO dto) {
        final Response<DepartamentoDTO> response = new Response<>();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            facade.execute(dto);
            response.addSuccesMessage("Departamento registrado exitosamente");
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
