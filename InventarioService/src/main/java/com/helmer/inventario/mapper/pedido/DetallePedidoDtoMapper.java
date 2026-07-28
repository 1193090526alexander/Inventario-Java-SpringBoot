package com.helmer.inventario.mapper.pedido;

import com.helmer.inventario.CepaDTO;
import com.helmer.inventario.DetallePedidoDTO;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class DetallePedidoDtoMapper implements GenericDtoMapper<DetallePedidoDTO, DetallePedidoDomain> {

    private final CepaDtoMapper cepaDtoMapper;

    public DetallePedidoDtoMapper(CepaDtoMapper cepaDtoMapper) {
        this.cepaDtoMapper = cepaDtoMapper;
    }

    /**
     * La cepa se deja como referencia (solo id) para que el caso de uso la
     * hidrate contra su propio repositorio y confirme que el cliente del
     * pedido la tiene permitida (vía CepaCliente).
     */
    @Override
    public DetallePedidoDomain toDomain(DetallePedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        return DetallePedidoDomain.builder()
                .cepa(cepaReferencia(dto.getCepa()))
                .cantidad(dto.getCantidad())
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
                .build();
    }

    private CepaDomain cepaReferencia(CepaDTO cepaDTO) {
        if (cepaDTO == null) {
            return null;
        }
        return CepaDomain.builder().idcepa(cepaDTO.getIdcepa()).build();
    }
}
