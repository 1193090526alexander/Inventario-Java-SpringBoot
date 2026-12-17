package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.DetallePedidoDTO;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class DetallePedidoDtoMapper implements GenericDtoMapper<DetallePedidoDTO, DetallePedidoDomain> {

    private final CepaDtoMapper cepaDtoMapper;
    private final EstadoPedidoDtoMapper estadoPedidoDtoMapper;

    public DetallePedidoDtoMapper(CepaDtoMapper cepaDtoMapper, EstadoPedidoDtoMapper estadoPedidoDtoMapper) {
        this.cepaDtoMapper = cepaDtoMapper;
        this.estadoPedidoDtoMapper = estadoPedidoDtoMapper;
    }

    /**
     * La cepa se deja como referencia (solo id) para que el caso de uso la
     * hidrate contra su propio repositorio y confirme que el cliente del
     * pedido la tiene permitida (vía CepaCliente). estadoDetallePedido no lo
     * manda el cliente al crear un pedido (el caso de uso lo fija en
     * PENDIENTE); si llega, se mapea igual por completitud.
     */
    @Override
    public DetallePedidoDomain toDomain(DetallePedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        return DetallePedidoDomain.builder()
                .cepa(cepaReferencia(dto.getCepa()))
                .cantidad(dto.getCantidad())
                .estadoDetallePedido(estadoPedidoDtoMapper.toDomain(dto.getEstadoDetallePedido()))
                .build();
    }

    @Override
    public DetallePedidoDTO toDto(DetallePedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        return DetallePedidoDTO.builder()
                .iddetalle(domain.getIddetalle())
                .cepa(cepaDtoMapper.toDto(domain.getCepa()))
                .cantidad(domain.getCantidad())
                .estadoDetallePedido(estadoPedidoDtoMapper.toDto(domain.getEstadoDetallePedido()))
                .build();
    }

    private CepaDomain cepaReferencia(CepaDTO cepaDTO) {
        if (cepaDTO == null) {
            return null;
        }
        return CepaDomain.builder().idcepa(cepaDTO.getIdcepa()).build();
    }
}
