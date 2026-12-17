package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.PedidoDTO;
import com.helmer.inventario.SedeDTO;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoDtoMapper;
import com.helmer.inventario.mapper.sede.SedeDtoMapper;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class PedidoDtoMapper implements GenericDtoMapper<PedidoDTO, PedidoDomain> {

    private final SedeDtoMapper sedeDtoMapper;
    private final EstadoPedidoDtoMapper estadoPedidoDtoMapper;
    private final DetallePedidoDtoMapper detallePedidoDtoMapper;

    public PedidoDtoMapper(
            SedeDtoMapper sedeDtoMapper,
            EstadoPedidoDtoMapper estadoPedidoDtoMapper,
            DetallePedidoDtoMapper detallePedidoDtoMapper) {
        this.sedeDtoMapper = sedeDtoMapper;
        this.estadoPedidoDtoMapper = estadoPedidoDtoMapper;
        this.detallePedidoDtoMapper = detallePedidoDtoMapper;
    }

    /**
     * Usado al registrar un pedido nuevo: fechasolicitud siempre es "hoy" y
     * estadoPedido lo fija el caso de uso con el estado inicial del flujo, sin
     * importar lo que traiga el DTO. La sede se deja como referencia (solo id)
     * para que el caso de uso la hidrate y confirme que pertenece al cliente
     * del pedido.
     */
    @Override
    public PedidoDomain toDomain(PedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        List<com.helmer.inventario.domain.DetallePedidoDomain> detalles = dto.getDetalles() == null
                ? List.of()
                : dto.getDetalles().stream().map(detallePedidoDtoMapper::toDomain).toList();

        return PedidoDomain.builder()
                .idcliente(dto.getIdcliente())
                .idempleado(dto.getIdempleado())
                .idempresa(dto.getIdempresa())
                .fechasolicitud(new Date())
                .sede(sedeReferencia(dto.getSede()))
                .fechaenvio(dto.getFechaenvio())
                .pedidoanticipado(dto.isPedidoanticipado())
                .enviosparciales(dto.isEnviosparciales())
                .detalles(detalles)
                .build();
    }

    @Override
    public PedidoDTO toDto(PedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        return PedidoDTO.builder()
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .idempleado(domain.getIdempleado())
                .fechasolicitud(domain.getFechasolicitud())
                .sede(sedeDtoMapper.toDto(domain.getSede()))
                .fechaenvio(domain.getFechaenvio())
                .estadoPedido(estadoPedidoDtoMapper.toDto(domain.getEstadoPedido()))
                .pedidoanticipado(domain.isPedidoanticipado())
                .enviosparciales(domain.isEnviosparciales())
                .detalles(domain.getDetalles().stream().map(detallePedidoDtoMapper::toDto).toList())
                .build();
    }

    private SedeDomain sedeReferencia(SedeDTO sedeDTO) {
        if (sedeDTO == null) {
            return null;
        }
        return SedeDomain.builder().idsede(sedeDTO.getIdsede()).build();
    }
}
