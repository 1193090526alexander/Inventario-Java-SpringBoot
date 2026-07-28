package com.helmer.inventario.InventarioApi.exception;

import com.helmer.inventario.InventarioApi.response.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Cubre los fallos que ocurren ANTES de que el código de un controller
 * empiece a ejecutarse (bean validation de {@code @Valid}, JSON mal formado,
 * negaciones de {@code @PreAuthorize}), así cada controller no tiene que
 * duplicar ese manejo y la respuesta mantiene siempre el mismo formato
 * {@link Response}. Los controllers conservan su propio try/catch para los
 * errores que sí ocurren durante la ejecución del caso de uso.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response<Object>> manejarValidacion(MethodArgumentNotValidException exception) {
        Response<Object> response = new Response<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                response.addErrorMessage(error.getDefaultMessage()));
        if (response.getMessageList().isEmpty()) {
            response.addErrorMessage("Los datos enviados no son válidos");
        }
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Response<Object>> manejarJsonInvalido(HttpMessageNotReadableException exception) {
        Response<Object> response = new Response<>();
        response.addErrorMessage("El cuerpo de la solicitud es inválido o está mal formado");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Response<Object>> manejarAccesoDenegado(AccessDeniedException exception) {
        Response<Object> response = new Response<>();
        response.addErrorMessage("No tiene permiso para acceder a este recurso");
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
}
