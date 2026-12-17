package com.helmer.inventario.validator.pedido;

import com.helmer.inventario.CepaClienteRepository;
import com.helmer.inventario.CepaId;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.ConfiguracionEmpresaEntity;
import com.helmer.inventario.ConfiguracionEmpresaRepository;
import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.SedeRepository;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Valida los datos de un pedido nuevo. Las reglas cruzadas (la sede debe ser
 * del mismo cliente, las cepas deben estar habilitadas para ese cliente vía
 * CepaCliente) quedan aquí porque necesitan consultar varios repositorios a
 * la vez, algo que el dominio no puede hacer por sí solo.
 */
@Component
public class PedidoValidator {

    private static final int DIAS_MINIMOS_ENVIO = 12;

    private final ClienteRepository clienteRepository;
    private final SedeRepository sedeRepository;
    private final CepaRepository cepaRepository;
    private final CepaClienteRepository cepaClienteRepository;
    private final ConfiguracionEmpresaRepository configuracionEmpresaRepository;

    public PedidoValidator(
            ClienteRepository clienteRepository,
            SedeRepository sedeRepository,
            CepaRepository cepaRepository,
            CepaClienteRepository cepaClienteRepository,
            ConfiguracionEmpresaRepository configuracionEmpresaRepository) {
        this.clienteRepository = clienteRepository;
        this.sedeRepository = sedeRepository;
        this.cepaRepository = cepaRepository;
        this.cepaClienteRepository = cepaClienteRepository;
        this.configuracionEmpresaRepository = configuracionEmpresaRepository;
    }

    public void validarCrear(PedidoDomain domain) {
        validarDominio(domain);
        UUID idempresa = validarClienteOEmpleado(domain);
        if (domain.getIdcliente() != null) {
            validarSede(domain.getSede(), domain.getIdcliente());
        }
        validarFechaEnvio(domain.getFechaenvio());
        validarDetalles(domain.getDetalles(), domain.getIdcliente(), idempresa);
    }

    /**
     * Un pedido es EXACTAMENTE una de dos cosas: un pedido de cliente
     * (idcliente lleno, sede obligatoria) o una reserva interna hecha por un
     * empleado (idempleado lleno, sin sede ni cliente). Nunca ambos, nunca
     * ninguno. Devuelve la empresa a la que queda asociado el pedido, para
     * que el resto de la validación (cepas, litros por lote) no tenga que
     * volver a resolverla.
     */
    private UUID validarClienteOEmpleado(PedidoDomain domain) {
        boolean tieneCliente = domain.getIdcliente() != null;
        boolean tieneEmpleado = domain.getIdempleado() != null;

        if (tieneCliente == tieneEmpleado) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido llegó con idcliente=" + domain.getIdcliente() + " e idempleado=" + domain.getIdempleado(),
                    "El pedido debe tener un cliente o un empleado a cargo, pero no ambos ni ninguno"
            );
        }

        if (tieneCliente) {
            validarCliente(domain.getIdcliente());
            return clienteRepository.findById(domain.getIdcliente())
                    .map(cliente -> cliente.getEmpresa().getIdempresa())
                    .orElse(null);
        }

        if (domain.getIdempresa() == null) {
            throw ServiceCustomException.createTechnicalException(
                    "El pedido sin cliente llegó sin idempresa resuelta por el controller"
            );
        }
        return domain.getIdempresa();
    }

    /** Desde que cada línea (DetallePedido) tiene su propio estado y el del
     * pedido se calcula solo a partir de ellas (ver RecalculadorEstadoPedido),
     * el único estado que tiene sentido asignar a mano vía este endpoint
     * genérico es CANCELADO. Todo lo demás —PENDIENTE, EN_PROCESO,
     * EN_PRODUCCION, EN_CALIDAD, DISPONIBLE, EN_DESPACHO, ENVIADO,
     * ENTREGADO— lo calcula el sistema a medida que avanzan las líneas. */
    private static final String ESTADO_MANUAL_PERMITIDO = "CANCELADO";

    public void validarCambioEstado(String idpedido, String nombreEstado) {
        if (idpedido == null || idpedido.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El id del pedido llegó nulo al cambiar el estado",
                    "Debe indicar el pedido al que desea cambiar el estado"
            );
        }
        if (nombreEstado == null || nombreEstado.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del nuevo estado llegó vacío o nulo",
                    "Debe indicar a qué estado desea mover el pedido"
            );
        }
        if (!ESTADO_MANUAL_PERMITIDO.equalsIgnoreCase(nombreEstado)) {
            throw ServiceCustomException.createBusinessException(
                    "Se intentó asignar manualmente el estado '" + nombreEstado + "' al pedido " + idpedido,
                    "El estado del pedido se calcula solo a partir del estado de sus líneas — el único cambio manual permitido aquí es cancelar el pedido"
            );
        }
    }

    private void validarDominio(PedidoDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de pedido llegó nulo",
                    "Los datos del pedido son obligatorios"
            );
        }
    }

    private void validarCliente(UUID idcliente) {
        if (idcliente == null) {
            throw ServiceCustomException.createBusinessException(
                    "El id del cliente llegó nulo al registrar el pedido",
                    "Debe indicar a qué cliente pertenece el pedido"
            );
        }
        if (!clienteRepository.existsById(idcliente)) {
            throw ServiceCustomException.createBusinessException(
                    "No existe un cliente con id: " + idcliente,
                    "El cliente indicado no existe"
            );
        }
    }

    private void validarSede(SedeDomain sede, UUID idcliente) {
        if (sede == null || sede.getIdsede() == null) {
            throw ServiceCustomException.createBusinessException(
                    "La sede del pedido llegó nula",
                    "Debe seleccionar una sede de destino para el pedido"
            );
        }

        SedeEntity sedeEntity = sedeRepository.findById(sede.getIdsede())
                .orElseThrow(() -> ServiceCustomException.createBusinessException(
                        "No existe una sede con id: " + sede.getIdsede(),
                        "La sede seleccionada no existe"
                ));

        if (idcliente != null
                && (sedeEntity.getCliente() == null || !sedeEntity.getCliente().getIdcliente().equals(idcliente))) {
            throw ServiceCustomException.createBusinessException(
                    "La sede " + sede.getIdsede() + " no pertenece al cliente " + idcliente,
                    "La sede seleccionada no pertenece al cliente indicado"
            );
        }
    }

    private void validarFechaEnvio(Date fechaenvio) {
        if (fechaenvio == null) {
            throw ServiceCustomException.createBusinessException(
                    "La fecha de envío del pedido llegó nula",
                    "La fecha de envío es obligatoria"
            );
        }

        LocalDate fechaEnvioLocal = fechaenvio.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate fechaMinima = LocalDate.now().plusDays(DIAS_MINIMOS_ENVIO);

        if (!fechaEnvioLocal.isAfter(fechaMinima)) {
            throw ServiceCustomException.createBusinessException(
                    "La fecha de envío " + fechaEnvioLocal + " no supera los " + DIAS_MINIMOS_ENVIO + " días mínimos desde hoy",
                    "La fecha de envío debe ser mayor a " + DIAS_MINIMOS_ENVIO + " días a partir de hoy"
            );
        }
    }

    private void validarDetalles(List<DetallePedidoDomain> detalles, UUID idcliente, UUID idempresa) {
        if (detalles == null || detalles.isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido llegó sin ninguna cepa en el detalle",
                    "Debe indicar al menos una cepa para el pedido"
            );
        }

        Set<String> idcepasVistas = new HashSet<>();
        for (DetallePedidoDomain detalle : detalles) {
            validarDetalle(detalle, idcliente, idempresa);
            if (!idcepasVistas.add(detalle.getCepa().getIdcepa())) {
                throw ServiceCustomException.createBusinessException(
                        "La cepa " + detalle.getCepa().getIdcepa() + " está repetida en el mismo pedido",
                        "No puede seleccionar la misma cepa dos veces en el mismo pedido"
                );
            }
        }
    }

    private void validarDetalle(DetallePedidoDomain detalle, UUID idcliente, UUID idempresa) {
        if (detalle == null
                || detalle.getCepa() == null
                || detalle.getCepa().getIdcepa() == null
                || detalle.getCepa().getIdcepa().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "Una línea del pedido llegó sin cepa",
                    "Debe seleccionar una cepa válida en cada línea del pedido"
            );
        }
        if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
            throw ServiceCustomException.createBusinessException(
                    "La cantidad de la cepa " + detalle.getCepa().getIdcepa() + " es inválida: " + detalle.getCantidad(),
                    "La cantidad debe ser un número mayor a cero"
            );
        }

        String idcepa = detalle.getCepa().getIdcepa();
        if (idempresa == null || !cepaRepository.existsById(new CepaId(idempresa, idcepa))) {
            throw ServiceCustomException.createBusinessException(
                    "No existe una cepa con id: " + idcepa,
                    "La cepa " + idcepa + " no existe"
            );
        }
        if (idcliente != null && !cepaClienteRepository.existsByClienteIdclienteAndCepaIdcepa(idcliente, idcepa)) {
            throw ServiceCustomException.createBusinessException(
                    "La cepa " + idcepa + " no está asignada al cliente " + idcliente,
                    "La cepa " + idcepa + " no está entre las cepas permitidas para este cliente"
            );
        }

        int litrosPorLote = litrosPorLoteDe(idempresa);
        if (idcliente == null) {
            // Reserva interna: siempre se toma exactamente el litrosporlote
            // configurado, no un valor libre ni menor.
            if (!detalle.getCantidad().equals(litrosPorLote)) {
                throw ServiceCustomException.createBusinessException(
                        "La reserva interna de la cepa " + idcepa + " pide " + detalle.getCantidad()
                                + " pero debe ser exactamente " + litrosPorLote + " litros por lote configurado para la empresa " + idempresa,
                        "Una reserva interna siempre toma " + litrosPorLote
                                + " litros (el configurado para tu empresa en Empresa → Configuración), no puede pedir menos ni más"
                );
            }
        } else if (detalle.getCantidad() > litrosPorLote) {
            throw ServiceCustomException.createBusinessException(
                    "La línea de la cepa " + idcepa + " pide " + detalle.getCantidad()
                            + " y supera el tope de " + litrosPorLote + " litros por lote configurado para la empresa " + idempresa,
                    "Ninguna línea del pedido puede superar " + litrosPorLote
                            + " (el máximo de litros por lote configurado para tu empresa en Empresa → Configuración)"
            );
        }
    }

    /** Mismo tope que se usa para agrupar producción (ver DemandaValidator):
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
}
