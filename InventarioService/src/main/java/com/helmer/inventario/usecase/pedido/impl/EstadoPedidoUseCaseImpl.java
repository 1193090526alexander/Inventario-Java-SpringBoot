package com.helmer.inventario.usecase.pedido.impl;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.domain.CambioEstadoPedidoComando;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoEntityMapper;
import com.helmer.inventario.mapper.pedido.PedidoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.EstadoPedidoUseCase;
import com.helmer.inventario.validator.pedido.PedidoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadoPedidoUseCaseImpl implements EstadoPedidoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(EstadoPedidoUseCaseImpl.class);

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final PedidoEntityMapper pedidoEntityMapper;
    private final EstadoPedidoEntityMapper estadoPedidoEntityMapper;
    private final PedidoValidator pedidoValidator;

    public EstadoPedidoUseCaseImpl(
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            PedidoEntityMapper pedidoEntityMapper,
            EstadoPedidoEntityMapper estadoPedidoEntityMapper,
            PedidoValidator pedidoValidator) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.pedidoEntityMapper = pedidoEntityMapper;
        this.estadoPedidoEntityMapper = estadoPedidoEntityMapper;
        this.pedidoValidator = pedidoValidator;
    }

    @Override
    @Transactional
    public String execute(CambioEstadoPedidoComando comando) {
        try {
            pedidoValidator.validarCambioEstado(
                    comando == null ? null : comando.getIdpedido(),
                    comando == null ? null : comando.getNombreEstado()
            );

            PedidoEntity pedidoEntity = pedidoRepository.findById(comando.getIdpedido())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un pedido con id: " + comando.getIdpedido(),
                            "El pedido indicado no existe"
                    ));

            EstadoPedidoEntity nuevoEstadoEntity = estadoPedidoRepository.findByNombreIgnoreCase(comando.getNombreEstado())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un estado de pedido llamado: " + comando.getNombreEstado(),
                            "El estado indicado no existe"
                    ));

            PedidoDomain pedidoActual = pedidoEntityMapper.toDomain(pedidoEntity);
            EstadoPedidoDomain nuevoEstadoDomain = estadoPedidoEntityMapper.toDomain(nuevoEstadoEntity);
            PedidoDomain pedidoActualizado = pedidoActual.cambiarEstado(nuevoEstadoDomain);

            pedidoEntity.setEstadoPedido(nuevoEstadoEntity);
            pedidoRepository.save(pedidoEntity);

            // El único cambio manual permitido es CANCELADO (ver
            // PedidoValidator.validarCambioEstado) — se propaga a cada línea
            // para que quede consistente con el estado del pedido.
            for (DetallePedidoEntity detalle : pedidoEntity.getDetalles()) {
                detalle.setEstadoDetallePedido(nuevoEstadoEntity);
                detallePedidoRepository.save(detalle);
            }

            return "Estado del pedido actualizado a " + pedidoActualizado.getEstadoPedido().getNombre();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio cambiando estado del pedido {}", comando != null ? comando.getIdpedido() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado del pedido. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando estado del pedido {}", comando != null ? comando.getIdpedido() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado del pedido. Por favor intente nuevamente");
        }
    }
}
