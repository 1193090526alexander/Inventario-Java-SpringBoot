package com.helmer.inventario.validator.cliente;

import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.MunicipioRepository;
import com.helmer.inventario.TipoCultivoRepository;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class ClienteValidator {

    private static final int LONGITUD_MAXIMA_TEXTO = 100;
    private static final int LONGITUD_MAXIMA_DIRECCION = 150;
    private static final int LONGITUD_MINIMA_NOMBRE = 3;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";
    private static final String SOLO_DIGITOS = "^[0-9]+$";
    private static final String FORMATO_TELEFONO = "^[0-9]{7,10}$";
    private static final String FORMATO_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final ClienteRepository clienteRepository;
    private final MunicipioRepository municipioRepository;
    private final TipoCultivoRepository tipoCultivoRepository;

    public ClienteValidator(ClienteRepository clienteRepository, MunicipioRepository municipioRepository, TipoCultivoRepository tipoCultivoRepository) {
        this.clienteRepository = clienteRepository;
        this.municipioRepository = municipioRepository;
        this.tipoCultivoRepository = tipoCultivoRepository;
    }

    public void validarCrear(ClienteDomain domain) {
        validarDominio(domain);
        validarCamposComunes(domain);
        validarUnico(clienteRepository.existsByNitIgnoreCase(domain.getNit().trim()), "El NIT ya se encuentra registrado");
        validarUnico(clienteRepository.existsByEmailIgnoreCase(domain.getEmail().trim()), "El email ya se encuentra registrado");
        validarUnico(clienteRepository.existsByCorreorepresentantelegalIgnoreCase(domain.getCorreorepresentantelegal().trim()), "El correo del representante legal ya se encuentra registrado");
        validarUnico(clienteRepository.existsByDocumentorepresentante(domain.getDocumentorepresentante  ()), "El documento del representante legal ya se encuentra registrado");
    }

    public void validarActualizar(ClienteDomain domain) {
        validarDominio(domain);
        validarIdClienteObligatorio(domain.getIdcliente());
        validarCamposComunes(domain);
        validarUnico(clienteRepository.existsByNitIgnoreCaseAndIdclienteNot(domain.getNit().trim(), domain.getIdcliente()), "El NIT ya se encuentra registrado en otro cliente");
        validarUnico(clienteRepository.existsByEmailIgnoreCaseAndIdclienteNot(domain.getEmail().trim(), domain.getIdcliente()), "El email ya se encuentra registrado en otro cliente");
        validarUnico(clienteRepository.existsByCorreorepresentantelegalIgnoreCaseAndIdclienteNot(domain.getCorreorepresentantelegal().trim(), domain.getIdcliente()), "El correo del representante legal ya se encuentra registrado en otro cliente");
        validarUnico(clienteRepository.existsByDocumentorepresentanteAndIdclienteNot(domain.getDocumentorepresentante(), domain.getIdcliente()), "El documento del representante legal ya se encuentra registrado en otro cliente");
    }

    private void validarCamposComunes(ClienteDomain domain) {
        validarFinca(domain.getFinca());
        validarNit(domain.getNit());
        validarContacto(domain.getContacto());
        validarEmail(domain.getEmail());
        validarRepresentanteLegal(domain.getRepresentantelegal());
        validarCorreoRepresentanteLegal(domain.getCorreorepresentantelegal());
        validarDocumentoRepresentante(domain.getDocumentorepresentante());
        validarMunicipio(domain.getMunicipio());
        validarTipoCultivo(domain.getTipoCultivo());
        validarDireccion(domain.getDireccion());
        validarFechaInicioContrato(domain.getFechainiciocontrato());
        validarFechaInicioProduccion(domain.getFechainiciocontrato(), domain.getFechainicioproduccion());
    }

    private void validarDominio(ClienteDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de cliente llegó nulo",
                    "Los datos del cliente son obligatorios"
            );
        }
    }

    private void validarIdClienteObligatorio(UUID idcliente) {
        if (idcliente == null) {
            throw ServiceCustomException.createBusinessException(
                    "El id del cliente llegó nulo en una actualización",
                    "Debe indicar el cliente que desea actualizar"
            );
        }
    }

    private void validarFinca(String finca) {
        if (finca == null || finca.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la finca llegó vacío o nulo",
                    "El nombre de la finca es obligatorio"
            );
        }
        if (finca.trim().length() > LONGITUD_MAXIMA_TEXTO) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la finca supera los " + LONGITUD_MAXIMA_TEXTO + " caracteres",
                    "El nombre de la finca debe contener máximo " + LONGITUD_MAXIMA_TEXTO + " caracteres"
            );
        }
    }

    private void validarNit(String nit) {
        if (nit == null || nit.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El NIT llegó vacío o nulo",
                    "El NIT es obligatorio"
            );
        }
        if (!nit.trim().matches(SOLO_DIGITOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El NIT contiene caracteres inválidos: " + nit,
                    "El NIT solo debe contener números"
            );
        }
    }

    private void validarContacto(String contacto) {
        if (contacto == null || contacto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El número de contacto llegó vacío o nulo",
                    "El número de contacto es obligatorio"
            );
        }
        if (!contacto.trim().matches(FORMATO_TELEFONO)) {
            throw ServiceCustomException.createBusinessException(
                    "El número de contacto tiene un formato inválido: " + contacto,
                    "El número de contacto debe tener entre 7 y 10 dígitos"
            );
        }
    }

    private void validarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El email del cliente llegó vacío o nulo",
                    "El email es obligatorio"
            );
        }
        if (!email.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El email del cliente tiene un formato inválido: " + email,
                    "El email tiene un formato inválido"
            );
        }
    }

    private void validarRepresentanteLegal(String representantelegal) {
        if (representantelegal == null || representantelegal.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del representante legal llegó vacío o nulo",
                    "El nombre del representante legal es obligatorio"
            );
        }
        if (!representantelegal.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del representante legal contiene caracteres inválidos: " + representantelegal,
                    "El nombre del representante legal solo debe contener letras y espacios"
            );
        }
        if (representantelegal.trim().length() < LONGITUD_MINIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del representante legal es demasiado corto",
                    "El nombre del representante legal debe tener al menos " + LONGITUD_MINIMA_NOMBRE + " caracteres"
            );
        }
    }

    private void validarCorreoRepresentanteLegal(String correorepresentantelegal) {
        if (correorepresentantelegal == null || correorepresentantelegal.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del representante legal llegó vacío o nulo",
                    "El correo del representante legal es obligatorio"
            );
        }
        if (!correorepresentantelegal.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del representante legal tiene un formato inválido: " + correorepresentantelegal,
                    "El correo del representante legal tiene un formato inválido"
            );
        }
    }

    private void validarDocumentoRepresentante(String documentorepresentante) {
        if (documentorepresentante == null || documentorepresentante.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El documento del representante legal llegó vacío o nulo",
                    "El documento del representante legal es obligatorio"
            );
        }
        if (!documentorepresentante.trim().matches(SOLO_DIGITOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El documento del representante legal es inválido: " + documentorepresentante,
                    "El documento del representante legal solo debe contener números"
            );
        }
    }

    private void validarMunicipio(MunicipioDomain municipio) {
        if (municipio == null || municipio.getIdmunicipio() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El municipio del cliente llegó nulo",
                    "Debe seleccionar un municipio para el cliente"
            );
        }
        if (!municipioRepository.existsById(municipio.getIdmunicipio())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un municipio con id: " + municipio.getIdmunicipio(),
                    "El municipio seleccionado no existe"
            );
        }
    }

    private void validarTipoCultivo(TipoCultivoDomain tipoCultivo) {
        if (tipoCultivo == null || tipoCultivo.getIdtipocultivo() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El tipo de cultivo del cliente llegó nulo",
                    "Debe seleccionar un tipo de cultivo para el cliente"
            );
        }
        if (!tipoCultivoRepository.existsById(tipoCultivo.getIdtipocultivo())) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un tipo de cultivo con id: " + tipoCultivo.getIdtipocultivo(),
                    "El tipo de cultivo seleccionado no existe"
            );
        }
    }

    private void validarDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La dirección del cliente llegó vacía o nula",
                    "La dirección es obligatoria"
            );
        }
        if (direccion.trim().length() > LONGITUD_MAXIMA_DIRECCION) {
            throw ServiceCustomException.createBusinessException(
                    "La dirección supera los " + LONGITUD_MAXIMA_DIRECCION + " caracteres",
                    "La dirección debe contener máximo " + LONGITUD_MAXIMA_DIRECCION + " caracteres"
            );
        }
    }

    private void validarFechaInicioContrato(Date fechainiciocontrato) {
        if (fechainiciocontrato == null) {
            throw ServiceCustomException.createBusinessException(
                    "La fecha de inicio de contrato llegó nula",
                    "La fecha de inicio de contrato es obligatoria"
            );
        }
    }

    private void validarFechaInicioProduccion(Date fechainiciocontrato, Date fechainicioproduccion) {
        if (fechainicioproduccion != null && fechainiciocontrato != null && fechainicioproduccion.before(fechainiciocontrato)) {
            throw ServiceCustomException.createBusinessException(
                    "La fecha de inicio de producción es anterior a la fecha de inicio de contrato",
                    "La fecha de inicio de producción no puede ser anterior a la fecha de inicio de contrato"
            );
        }
    }

    private void validarUnico(boolean existe, String mensajeUsuario) {
        if (existe) {
            throw ServiceCustomException.createBusinessException(mensajeUsuario, mensajeUsuario);
        }
    }
}
