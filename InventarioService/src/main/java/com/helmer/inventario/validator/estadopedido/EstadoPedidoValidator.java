package com.helmer.inventario.validator.estadopedido;

import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

@Component
public class EstadoPedidoValidator {

    private static final int LONGITUD_MINIMA_NOMBRE = 3;
    private static final int LONGITUD_MAXIMA_NOMBRE = 50;

    private final EstadoPedidoRepository estadoPedidoRepository;

    public EstadoPedidoValidator(EstadoPedidoRepository estadoPedidoRepository) {
        this.estadoPedidoRepository = estadoPedidoRepository;
    }

    public void validarCrear(EstadoPedidoDomain domain) {
        validarDominio(domain);
        validarNombre(domain.getNombre());
        validarNombreUnico(domain.getNombre());
    }

    private void validarDominio(EstadoPedidoDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de estado de pedido llegó nulo",
                    "Los datos del estado son obligatorios"
            );
        }
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del estado de pedido llegó vacío o nulo",
                    "El nombre del estado es obligatorio"
            );
        }
        if (nombre.trim().length() < LONGITUD_MINIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del estado de pedido es demasiado corto",
                    "El nombre del estado debe tener al menos " + LONGITUD_MINIMA_NOMBRE + " caracteres"
            );
        }
        if (nombre.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del estado de pedido supera los " + LONGITUD_MAXIMA_NOMBRE + " caracteres",
                    "El nombre del estado debe contener máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarNombreUnico(String nombre) {
        if (estadoPedidoRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe un estado de pedido registrado con el nombre: " + nombre,
                    "Ya existe un estado de pedido registrado con ese nombre"
            );
        }
    }
}
