package com.helmer.inventario.validator.usuariofinca;

import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.UsuarioFincaDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UsuarioFincaValidator {

    private static final int LONGITUD_MINIMA_NOMBRE = 3;
    private static final int LONGITUD_MAXIMA_NOMBRE = 150;
    private static final int LONGITUD_MINIMA_CONTRASENA = 8;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";
    private static final String SOLO_DIGITOS = "^[0-9]+$";
    private static final String FORMATO_TELEFONO = "^[0-9]{7,10}$";
    private static final String FORMATO_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final ClienteRepository clienteRepository;

    public UsuarioFincaValidator(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public void validarCrear(UsuarioFincaDomain domain) {
        validarDominio(domain);
        validarCliente(domain.getIdcliente());
        validarNombreCompleto(domain.getNombreCompleto());
        validarCedula(domain.getCedula());
        validarTelefono(domain.getTelefono());
        validarCorreo(domain.getCorreo());
        validarContrasena(domain.getContrasena());
    }

    private void validarDominio(UsuarioFincaDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de usuario de finca llegó nulo",
                    "Los datos del usuario son obligatorios"
            );
        }
    }

    private void validarCliente(UUID idcliente) {
        if (idcliente == null) {
            throw ServiceCustomException.createBusinessException(
                    "El id del cliente llegó nulo al registrar el usuario de finca",
                    "Debe indicar a qué finca pertenece este usuario"
            );
        }
        if (!clienteRepository.existsById(idcliente)) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un cliente con id: " + idcliente,
                    "La finca indicada no existe"
            );
        }
    }

    private void validarNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo del usuario de finca llegó vacío o nulo",
                    "El nombre completo es obligatorio"
            );
        }
        if (!nombreCompleto.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo contiene caracteres inválidos: " + nombreCompleto,
                    "El nombre completo solo debe contener letras y espacios"
            );
        }
        if (nombreCompleto.trim().length() < LONGITUD_MINIMA_NOMBRE || nombreCompleto.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo tiene una longitud inválida",
                    "El nombre completo debe tener entre " + LONGITUD_MINIMA_NOMBRE + " y " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
        if (nombreCompleto.trim().split("\\s+").length < 2) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo no tiene apellido: " + nombreCompleto,
                    "Debe indicar nombre y apellido"
            );
        }
    }

    private void validarCedula(String cedula) {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La cédula del usuario de finca llegó vacía o nula",
                    "La cédula es obligatoria"
            );
        }
        if (!cedula.trim().matches(SOLO_DIGITOS)) {
            throw ServiceCustomException.createBusinessException(
                    "La cédula contiene caracteres inválidos: " + cedula,
                    "La cédula solo debe contener números"
            );
        }
    }

    private void validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El teléfono del usuario de finca llegó vacío o nulo",
                    "El teléfono es obligatorio"
            );
        }
        if (!telefono.trim().matches(FORMATO_TELEFONO)) {
            throw ServiceCustomException.createBusinessException(
                    "El teléfono tiene un formato inválido: " + telefono,
                    "El teléfono debe tener entre 7 y 10 dígitos"
            );
        }
    }

    private void validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del usuario de finca llegó vacío o nulo",
                    "El correo es obligatorio"
            );
        }
        if (!correo.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El correo tiene un formato inválido: " + correo,
                    "El correo tiene un formato inválido"
            );
        }
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del usuario de finca llegó vacía o nula",
                    "La contraseña es obligatoria"
            );
        }
        if (contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del usuario de finca es demasiado corta",
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres"
            );
        }
    }
}
