package com.helmer.inventario.validator.sede;

import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Valida los datos de una sede registrada manualmente (ver RegistrarSedeUseCase).
 * La sede principal que se crea automáticamente al registrar un cliente reutiliza
 * datos que el propio ClienteValidator ya validó, así que no pasa por aquí
 * (ver RegistrarSedePrincipalUseCase).
 */
@Component
public class SedeValidator {

    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DIRECCION = 150;
    private static final int LONGITUD_MAXIMA_REFERENCIA = 150;
    private static final int LONGITUD_MINIMA_NOMBRE = 3;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";
    private static final String FORMATO_TELEFONO = "^[0-9]{7,10}$";
    private static final String FORMATO_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final ClienteRepository clienteRepository;
    private final MunicipioRepository municipioRepository;

    public SedeValidator(ClienteRepository clienteRepository, MunicipioRepository municipioRepository) {
        this.clienteRepository = clienteRepository;
        this.municipioRepository = municipioRepository;
    }

    public void validarCrear(SedeDomain domain) {
        validarDominio(domain);
        validarNombreSede(domain.getNombresede());
        validarMunicipio(domain.getMunicipio());
        validarDireccion(domain.getDireccion());
        validarReferenciaEspecifica(domain.getReferenciaespecifica());
        validarNombreContacto(domain.getNombrecontacto());
        validarTelefonoContacto(domain.getTelefonocontacto());
        validarCorreoContacto(domain.getCorreocontacto());
        validarCliente(domain.getIdcliente());
    }

    private void validarDominio(SedeDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de sede llegó nulo",
                    "Los datos de la sede son obligatorios"
            );
        }
    }

    private void validarNombreSede(String nombresede) {
        if (nombresede == null || nombresede.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la sede llegó vacío o nulo",
                    "El nombre de la sede es obligatorio"
            );
        }
        if (nombresede.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la sede supera los " + LONGITUD_MAXIMA_NOMBRE + " caracteres",
                    "El nombre de la sede debe contener máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarMunicipio(MunicipioDomain municipio) {
        if (municipio == null || municipio.getIdmunicipio() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El municipio de la sede llegó nulo",
                    "Debe seleccionar un municipio para la sede"
            );
        }
        if (!municipioRepository.existsById(municipio.getIdmunicipio())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un municipio con id: " + municipio.getIdmunicipio(),
                    "El municipio seleccionado no existe"
            );
        }
    }

    private void validarDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La dirección de la sede llegó vacía o nula",
                    "La dirección de la sede es obligatoria"
            );
        }
        if (direccion.trim().length() > LONGITUD_MAXIMA_DIRECCION) {
            throw ServiceCustomException.createBusinessException(
                    "La dirección de la sede supera los " + LONGITUD_MAXIMA_DIRECCION + " caracteres",
                    "La dirección debe contener máximo " + LONGITUD_MAXIMA_DIRECCION + " caracteres"
            );
        }
    }

    private void validarReferenciaEspecifica(String referenciaespecifica) {
        if (referenciaespecifica != null && referenciaespecifica.trim().length() > LONGITUD_MAXIMA_REFERENCIA) {
            throw ServiceCustomException.createBusinessException(
                    "La referencia específica de la sede supera los " + LONGITUD_MAXIMA_REFERENCIA + " caracteres",
                    "La referencia específica debe contener máximo " + LONGITUD_MAXIMA_REFERENCIA + " caracteres"
            );
        }
    }

    private void validarNombreContacto(String nombrecontacto) {
        if (nombrecontacto == null || nombrecontacto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del contacto de la sede llegó vacío o nulo",
                    "El nombre del contacto de la sede es obligatorio"
            );
        }
        if (!nombrecontacto.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del contacto de la sede contiene caracteres inválidos: " + nombrecontacto,
                    "El nombre del contacto solo debe contener letras y espacios"
            );
        }
        if (nombrecontacto.trim().length() < LONGITUD_MINIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del contacto de la sede es demasiado corto",
                    "El nombre del contacto debe tener al menos " + LONGITUD_MINIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarTelefonoContacto(String telefonocontacto) {
        if (telefonocontacto == null || telefonocontacto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El teléfono del contacto de la sede llegó vacío o nulo",
                    "El teléfono del contacto de la sede es obligatorio"
            );
        }
        if (!telefonocontacto.trim().matches(FORMATO_TELEFONO)) {
            throw ServiceCustomException.createBusinessException(
                    "El teléfono del contacto de la sede tiene un formato inválido: " + telefonocontacto,
                    "El teléfono del contacto debe tener entre 7 y 10 dígitos"
            );
        }
    }

    private void validarCorreoContacto(String correocontacto) {
        if (correocontacto == null || correocontacto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del contacto de la sede llegó vacío o nulo",
                    "El correo del contacto de la sede es obligatorio"
            );
        }
        if (!correocontacto.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del contacto de la sede tiene un formato inválido: " + correocontacto,
                    "El correo del contacto tiene un formato inválido"
            );
        }
    }

    private void validarCliente(UUID idcliente) {
        if (idcliente == null) {
            throw ServiceCustomException.createBusinessException(
                    "El id del cliente llegó nulo al registrar la sede",
                    "Debe indicar a qué cliente pertenece la sede"
            );
        }
        if (!clienteRepository.existsById(idcliente)) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un cliente con id: " + idcliente,
                    "El cliente indicado no existe"
            );
        }
    }
}
