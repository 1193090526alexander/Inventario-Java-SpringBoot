package com.helmer.inventario.validator.despacho;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetalleDespachoLoteRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.CrearDespachoComando;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DespachoValidator {

    /** Un pedido deja de tener despacho "activo" solo cuando el anterior
     * llegó a ENTREGADO o se CANCELÓ — mientras tanto no puede tener otro. */
    private static final List<EstadoDespacho> ESTADOS_FINALES = List.of(EstadoDespacho.ENTREGADO, EstadoDespacho.CANCELADO);

    private final DespachoRepository despachoRepository;
    private final VerificadorDisponibilidadPedido verificadorDisponibilidadPedido;
    private final DetalleDespachoLoteRepository detalleDespachoLoteRepository;

    public DespachoValidator(
            DespachoRepository despachoRepository,
            VerificadorDisponibilidadPedido verificadorDisponibilidadPedido,
            DetalleDespachoLoteRepository detalleDespachoLoteRepository) {
        this.despachoRepository = despachoRepository;
        this.verificadorDisponibilidadPedido = verificadorDisponibilidadPedido;
        this.detalleDespachoLoteRepository = detalleDespachoLoteRepository;
    }

    public void validarCrear(CrearDespachoComando comando) {
        if (comando == null) {
            throw ServiceCustomException.createBusinessException(
                    "El comando de crear despacho llegó nulo",
                    "Los datos del despacho son obligatorios"
            );
        }
        if (comando.getFechaestimada() == null) {
            throw ServiceCustomException.createBusinessException(
                    "La fecha estimada de despacho llegó nula",
                    "La fecha estimada de despacho es obligatoria"
            );
        }
        if (comando.getIdresponsable() == null || comando.getIdresponsable().isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El responsable del despacho llegó vacío o nulo",
                    "Debe indicar quién es el responsable del despacho"
            );
        }
    }

    /** Regla: solo pedidos 100% disponibles en Kardex y sin otro despacho
     * activo pueden agregarse a un despacho. */
    public void validarPedidoParaAsignar(PedidoEntity pedido) {
        if (pedido.getEstadoPedido() != null
                && List.of("CANCELADO", "ENVIADO", "ENTREGADO").contains(pedido.getEstadoPedido().getNombre())) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido " + pedido.getIdpedido() + " está en estado " + pedido.getEstadoPedido().getNombre() + ", no es despachable",
                    "Ese pedido no está disponible para despachar"
            );
        }
        if (!verificadorDisponibilidadPedido.esDespachable(pedido)) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido " + pedido.getIdpedido() + " no está 100% disponible en Kardex",
                    "El pedido no está completamente disponible en el Kardex todavía"
            );
        }
        if (despachoRepository.existsByPedidoIdpedidoAndEstadoNotIn(pedido.getIdpedido(), ESTADOS_FINALES)) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido " + pedido.getIdpedido() + " ya tiene un despacho activo",
                    "Ese pedido ya tiene un despacho en curso"
            );
        }
    }

    /** Regla: misma línea de pedido (implica misma cepa), cantidad ≤
     * pendiente del detalle, cantidad ≤ lo que de verdad queda libre en esa
     * fila de Kardex (descontando lo ya comprometido en otros despachos). */
    public void validarLote(DetalleDespachoEntity detalle, KardexEntity kardex, Integer cantidadAsignada) {
        if (cantidadAsignada == null || cantidadAsignada <= 0) {
            throw ServiceCustomException.createBusinessException(
                    "La cantidad asignada del lote llegó inválida: " + cantidadAsignada,
                    "La cantidad a asignar debe ser mayor a cero"
            );
        }
        if (kardex.getTipoKardex() != TipoKardex.RESERVADO) {
            throw ServiceCustomException.createBusinessException(
                    "El kardex " + kardex.getIdkardex() + " no está en estado RESERVADO",
                    "Ese lote ya no está disponible para despachar"
            );
        }
        if (kardex.getDetalle() == null || !kardex.getDetalle().getIddetalle().equals(detalle.getDetallePedido().getIddetalle())) {
            throw ServiceCustomException.createBusinessException(
                    "El kardex " + kardex.getIdkardex() + " no pertenece a la misma línea de pedido que el detalle " + detalle.getIddetalledespacho(),
                    "Ese lote no corresponde a este producto del pedido"
            );
        }
        if (cantidadAsignada > detalle.getCantidadpendiente()) {
            throw ServiceCustomException.createBusinessException(
                    "La cantidad asignada (" + cantidadAsignada + ") supera lo pendiente del detalle (" + detalle.getCantidadpendiente() + ")",
                    "No puede asignar más cantidad de la que falta por empacar"
            );
        }
        Integer yaComprometido = detalleDespachoLoteRepository.sumCantidadAsignadaByKardexIdkardex(kardex.getIdkardex());
        int disponibleEnLote = kardex.getCantidad() - (yaComprometido == null ? 0 : yaComprometido);
        if (cantidadAsignada > disponibleEnLote) {
            throw ServiceCustomException.createBusinessException(
                    "La cantidad asignada (" + cantidadAsignada + ") supera lo disponible en el lote (" + disponibleEnLote + ")",
                    "No puede asignar más cantidad de la que hay disponible en ese lote"
            );
        }
    }

    /** Segregación de funciones: quien valida no puede ser quien preparó el
     * despacho. */
    public void validarValidadorDistintoDelResponsable(DespachoEntity despacho, String idvalidador) {
        if (idvalidador == null || idvalidador.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El id del validador llegó vacío o nulo",
                    "Debe indicar quién está validando el despacho"
            );
        }
        if (idvalidador.equalsIgnoreCase(despacho.getIdresponsable())) {
            throw ServiceCustomException.createBusinessException(
                    "El validador " + idvalidador + " es el mismo responsable que preparó el despacho " + despacho.getIdespacho(),
                    "Quien valida el despacho no puede ser la misma persona que lo preparó"
            );
        }
    }

    public void validarEstadoActual(DespachoEntity despacho, EstadoDespacho esperado) {
        if (despacho.getEstado() != esperado) {
            throw ServiceCustomException.createBusinessException(
                    "El despacho " + despacho.getIdespacho() + " está en estado " + despacho.getEstado() + ", se esperaba " + esperado,
                    "El despacho no está en el estado correcto para esta acción"
            );
        }
    }
}
