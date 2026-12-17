package com.helmer.inventario.usecase.produccion.impl;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaId;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.EstadoProduccionRepository;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.ProduccionDetalleEntity;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.ProduccionDetalleRepository;
import com.helmer.inventario.ProduccionRepository;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.ItemProduccionComando;
import com.helmer.inventario.domain.RegistrarProduccionComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.impl.RecalculadorEstadoPedido;
import com.helmer.inventario.usecase.produccion.RegistrarProduccionUseCase;
import com.helmer.inventario.validator.demanda.DemandaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "Camino B" de la demanda: agrupa (pooling) varias líneas de pedido -o
 * cantidad de relleno sin dueño- de una misma cepa bajo una orden de
 * producción nueva. No genera Kardex todavía: eso pasa al terminar la
 * producción (ver AvanzarEstadoProduccionUseCaseImpl).
 */
@Service
public class RegistrarProduccionUseCaseImpl implements RegistrarProduccionUseCase {

    private static final String PREFIJO_OP = "OP-";
    private static final int LONGITUD_CONSECUTIVO_OP = 6;
    private static final String ESTADO_INICIAL = "SIN_INICIAR";
    private static final String ESTADO_PEDIDO_EN_PRODUCCION = "EN_PRODUCCION";

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarProduccionUseCaseImpl.class);

    private final ProduccionRepository produccionRepository;
    private final ProduccionDetalleRepository produccionDetalleRepository;
    private final CepaRepository cepaRepository;
    private final EmpresaRepository empresaRepository;
    private final EstadoProduccionRepository estadoProduccionRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final KardexRepository kardexRepository;
    private final DemandaValidator demandaValidator;
    private final RecalculadorEstadoPedido recalculadorEstadoPedido;

    public RegistrarProduccionUseCaseImpl(
            ProduccionRepository produccionRepository,
            ProduccionDetalleRepository produccionDetalleRepository,
            CepaRepository cepaRepository,
            EmpresaRepository empresaRepository,
            EstadoProduccionRepository estadoProduccionRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            KardexRepository kardexRepository,
            DemandaValidator demandaValidator,
            RecalculadorEstadoPedido recalculadorEstadoPedido) {
        this.produccionRepository = produccionRepository;
        this.produccionDetalleRepository = produccionDetalleRepository;
        this.cepaRepository = cepaRepository;
        this.empresaRepository = empresaRepository;
        this.estadoProduccionRepository = estadoProduccionRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.kardexRepository = kardexRepository;
        this.demandaValidator = demandaValidator;
        this.recalculadorEstadoPedido = recalculadorEstadoPedido;
    }

    @Override
    @Transactional
    public String execute(RegistrarProduccionComando comando) {
        try {
            demandaValidator.validarProduccion(comando);

            CepaEntity cepa = cepaRepository.findById(new CepaId(comando.getIdempresa(), comando.getIdcepa()))
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una cepa con id: " + comando.getIdcepa(),
                            "La cepa indicada no existe"
                    ));

            EstadoProduccionEntity estadoInicial = estadoProduccionRepository.findByEmpresaIdempresaAndNombreIgnoreCase(comando.getIdempresa(), ESTADO_INICIAL)
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe el estado de producción inicial '" + ESTADO_INICIAL + "'. Verifique la siembra de datos en estadoproduccion"
                    ));

            List<ProduccionDetalleEntity> detalleEntities = new ArrayList<>();
            List<DetallePedidoEntity> detallesReales = new ArrayList<>();
            for (ItemProduccionComando item : comando.getItems()) {
                ProduccionDetalleEntity detalleEntity = new ProduccionDetalleEntity();
                detalleEntity.setCantidad(item.getCantidad());

                if (item.getIddetalle() != null) {
                    DetallePedidoEntity detalle = resolverDetallePendiente(item.getIddetalle(), comando.getIdcepa());
                    detalleEntity.setDetalle(detalle);
                    detallesReales.add(detalle);
                }

                detalleEntities.add(detalleEntity);
            }

            ProduccionEntity produccionEntity = new ProduccionEntity();
            produccionEntity.setIdop(generarSiguienteIdOp());
            // lote queda en null: se calcula cuando la producción arranca (EN_PROCESO).
            produccionEntity.setEmpresa(empresaRepository.getReferenceById(comando.getIdempresa()));
            produccionEntity.setCepa(cepa);
            produccionEntity.setIdcepa(cepa.getIdcepa());
            produccionEntity.setEstadoProduccion(estadoInicial);
            produccionEntity.setIdprofesional(comando.getIdprofesional());
            // metodoProduccion queda en null: se asigna al "Iniciar producción" (junto con la fase).
            asignarPedidoSiEsUnicoyCompleto(produccionEntity, detallesReales, comando.getItems().size());

            for (ProduccionDetalleEntity detalleEntity : detalleEntities) {
                detalleEntity.setProduccion(produccionEntity);
            }
            produccionEntity.setDetalles(detalleEntities);

            produccionRepository.save(produccionEntity);
            marcarLineasEnProduccion(detallesReales, comando.getIdempresa());

            return "Producción registrada exitosamente con el id " + produccionEntity.getIdop();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la producción. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando producción", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la producción. Por favor intente nuevamente");
        }
    }

    private DetallePedidoEntity resolverDetallePendiente(java.util.UUID iddetalle, String idcepa) {
        DetallePedidoEntity detalle = detallePedidoRepository.findById(iddetalle)
                .orElseThrow(() -> ServiceCustomException.createBusinessException(
                        "No existe una línea de pedido con id: " + iddetalle,
                        "Una de las líneas de pedido indicadas ya no existe"
                ));

        if (!detalle.getCepa().getIdcepa().equals(idcepa)) {
            throw ServiceCustomException.createBusinessException(
                    "La línea de pedido " + iddetalle + " es de una cepa distinta a " + idcepa,
                    "Todas las líneas agrupadas deben ser de la misma cepa"
            );
        }
        if (kardexRepository.existsByDetalleIddetalleAndTipoKardex(iddetalle, TipoKardex.RESERVADO)) {
            throw ServiceCustomException.createBusinessException(
                    "La línea de pedido " + iddetalle + " ya tiene kardex reservado",
                    "Una de las líneas ya fue cubierta con stock existente"
            );
        }
        if (produccionDetalleRepository.existsByDetalleIddetalle(iddetalle)) {
            throw ServiceCustomException.createBusinessException(
                    "La línea de pedido " + iddetalle + " ya está agrupada en otra producción",
                    "Una de las líneas ya está agrupada en otra producción"
            );
        }
        return detalle;
    }

    /**
     * idpedido/idcliente en la producción solo se llenan cuando TODA la orden
     * es de un único pedido y sin cantidad de relleno; si se poolearon varias
     * líneas o hay relleno sin dueño, quedan en null y la trazabilidad real
     * vive en produccion_detalle -> detallepedido -> pedido.
     */
    private void asignarPedidoSiEsUnicoyCompleto(ProduccionEntity produccionEntity, List<DetallePedidoEntity> detallesReales, int totalItems) {
        if (detallesReales.size() != totalItems || detallesReales.isEmpty()) {
            return;
        }
        Set<String> idsPedidoDistintos = new HashSet<>();
        for (DetallePedidoEntity detalle : detallesReales) {
            idsPedidoDistintos.add(detalle.getPedido().getIdpedido());
        }
        if (idsPedidoDistintos.size() == 1) {
            var pedido = detallesReales.get(0).getPedido();
            produccionEntity.setPedido(pedido);
            produccionEntity.setCliente(pedido.getCliente());
        }
    }

    /**
     * Cada línea real (no relleno) que se agrupó en esta producción pasa a
     * EN_PRODUCCION — solo ESA línea, no el pedido completo: el resto de
     * las líneas de un mismo pedido pueden seguir PENDIENTE o estar en
     * cualquier otra etapa. El estado que ve el pedido se recalcula aparte
     * (ver RecalculadorEstadoPedido) a partir del de todas sus líneas.
     */
    private void marcarLineasEnProduccion(List<DetallePedidoEntity> detallesReales, java.util.UUID idempresa) {
        if (detallesReales.isEmpty()) {
            return;
        }

        EstadoPedidoEntity estadoEnProduccion = estadoPedidoRepository.findByEmpresaIdempresaAndNombreIgnoreCase(idempresa, ESTADO_PEDIDO_EN_PRODUCCION)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + ESTADO_PEDIDO_EN_PRODUCCION + "'. Verifique la siembra de datos en estadopedido"
                ));

        java.util.Map<String, com.helmer.inventario.PedidoEntity> pedidosTocados = new java.util.LinkedHashMap<>();
        for (DetallePedidoEntity detalle : detallesReales) {
            detalle.setEstadoDetallePedido(estadoEnProduccion);
            detallePedidoRepository.save(detalle);
            pedidosTocados.putIfAbsent(detalle.getPedido().getIdpedido(), detalle.getPedido());
        }
        pedidosTocados.values().forEach(recalculadorEstadoPedido::recalcular);
    }

    private String generarSiguienteIdOp() {
        int siguienteConsecutivo = produccionRepository.obtenerIdsConPrefijo(PREFIJO_OP).stream()
                .mapToInt(id -> Integer.parseInt(id.substring(PREFIJO_OP.length())))
                .max()
                .orElse(0) + 1;
        return PREFIJO_OP + String.format("%0" + LONGITUD_CONSECUTIVO_OP + "d", siguienteConsecutivo);
    }
}
