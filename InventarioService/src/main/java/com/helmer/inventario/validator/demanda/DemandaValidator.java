package com.helmer.inventario.validator.demanda;

import com.helmer.inventario.ConfiguracionEmpresaEntity;
import com.helmer.inventario.ConfiguracionEmpresaRepository;
import com.helmer.inventario.domain.CambioEstadoProduccionComando;
import com.helmer.inventario.domain.ItemProduccionComando;
import com.helmer.inventario.domain.ItemReservaComando;
import com.helmer.inventario.domain.RegistrarProduccionComando;
import com.helmer.inventario.domain.ReservarKardexComando;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Validación estructural de los comandos de Demanda. Las reglas que
 * necesitan resolver entidades contra varios repositorios a la vez
 * (¿alcanza el disponible del kardex?, ¿la cepa existe?, ¿el profesional es
 * válido?) quedan en los propios casos de uso, igual que ya hace
 * PedidoValidator con la sede/cepas de un pedido.
 */
@Component
public class DemandaValidator {

    private final ConfiguracionEmpresaRepository configuracionEmpresaRepository;

    public DemandaValidator(ConfiguracionEmpresaRepository configuracionEmpresaRepository) {
        this.configuracionEmpresaRepository = configuracionEmpresaRepository;
    }

    public void validarReservar(ReservarKardexComando comando) {
        if (comando == null || comando.getItems() == null || comando.getItems().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La reserva de kardex llegó sin items",
                    "Debe indicar al menos un lote a reservar"
            );
        }
        for (ItemReservaComando item : comando.getItems()) {
            if (item.getIdkardex() == null || item.getIddetalle() == null) {
                throw ServiceCustomException.createBusinessException(
                        "Un item de la reserva llegó sin kardex o sin línea de pedido",
                        "Debe indicar el lote y la línea de pedido a cubrir en cada selección"
                );
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw ServiceCustomException.createBusinessException(
                        "La cantidad del item de reserva es inválida: " + item.getCantidad(),
                        "La cantidad a reservar debe ser un número mayor a cero"
                );
            }
        }
    }

    public void validarProduccion(RegistrarProduccionComando comando) {
        if (comando == null) {
            throw ServiceCustomException.createBusinessException(
                    "El comando de producción llegó nulo",
                    "Los datos de la producción son obligatorios"
            );
        }
        if (comando.getIdcepa() == null || comando.getIdcepa().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "La cepa a producir llegó vacía o nula",
                    "Debe indicar la cepa a producir"
            );
        }
        if (comando.getItems() == null || comando.getItems().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La producción llegó sin líneas a agrupar",
                    "Debe indicar al menos una línea a agrupar en la producción"
            );
        }
        if (comando.getIdprofesional() == null) {
            throw ServiceCustomException.createBusinessException(
                    "El profesional de la producción llegó nulo",
                    "Debe seleccionar el profesional que ejecuta la producción"
            );
        }
        int totalCantidad = 0;
        for (ItemProduccionComando item : comando.getItems()) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw ServiceCustomException.createBusinessException(
                        "La cantidad de una línea de producción es inválida: " + item.getCantidad(),
                        "La cantidad de cada línea debe ser un número mayor a cero"
                );
            }
            totalCantidad += item.getCantidad();
        }

        int litrosPorLote = litrosPorLoteDe(comando.getIdempresa());
        if (totalCantidad > litrosPorLote) {
            throw ServiceCustomException.createBusinessException(
                    "La producción supera el tope de " + litrosPorLote + " litros por lote configurado para la empresa "
                            + comando.getIdempresa() + ": " + totalCantidad,
                    "No se pueden agrupar más de " + litrosPorLote + " litros en un mismo lote de producción (configurable en Empresa → Configuración)"
            );
        }
    }

    /** Mismo tope que se usa para validar un pedido (ver PedidoValidator):
     * "litros por lote" configurado por el ADMIN de la empresa en
     * Empresa → Configuración — nace en 0 cuando se registra la empresa, así
     * que hasta que no se configure, ni pedidos ni producción pueden
     * avanzar (a propósito: fuerza a configurarlo antes de operar). */
    private int litrosPorLoteDe(UUID idempresa) {
        ConfiguracionEmpresaEntity configuracion = configuracionEmpresaRepository.findById(idempresa)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe configuración de empresa para: " + idempresa
                ));
        if (configuracion.getLitrosporlote() == null || configuracion.getLitrosporlote() <= 0) {
            throw ServiceCustomException.createBusinessException(
                    "La empresa " + idempresa + " no tiene configurado un máximo de litros por lote (litrosporlote=" + configuracion.getLitrosporlote() + ")",
                    "Tu empresa todavía no tiene configurado el máximo de litros por lote — configúralo en Empresa → Configuración antes de continuar"
            );
        }
        return configuracion.getLitrosporlote();
    }

    public void validarCambioEstado(CambioEstadoProduccionComando comando) {
        if (comando == null || comando.getIdop() == null || comando.getIdop().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El id de la producción llegó nulo al cambiar el estado",
                    "Debe indicar la producción a la que desea cambiar el estado"
            );
        }
        if (comando.getNombreEstado() == null || comando.getNombreEstado().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del nuevo estado llegó vacío o nulo",
                    "Debe indicar a qué estado desea mover la producción"
            );
        }
        if ("TERMINADA".equalsIgnoreCase(comando.getNombreEstado()) && comando.getFechavencimiento() == null) {
            throw ServiceCustomException.createBusinessException(
                    "Falta la fecha de vencimiento al terminar la producción " + comando.getIdop(),
                    "Debe indicar la fecha de vencimiento del lote producido"
            );
        }
        if ("EN_PROCESO".equalsIgnoreCase(comando.getNombreEstado())) {
            if (comando.getIdestadoprocesoproduccion() == null) {
                throw ServiceCustomException.createBusinessException(
                        "Falta la fase de proceso al iniciar la producción " + comando.getIdop(),
                        "Debe seleccionar la fase de proceso con la que arranca la producción"
                );
            }
            if (comando.getIdmetodoproduccion() == null || comando.getIdmetodoproduccion().isBlank()) {
                throw ServiceCustomException.createBusinessException(
                        "Falta el método de producción al iniciar la producción " + comando.getIdop(),
                        "Debe seleccionar el método de producción con el que arranca la producción"
                );
            }
        }
    }
}
