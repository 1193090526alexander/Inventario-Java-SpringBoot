package com.helmer.inventario.mapper.kardex;

import com.helmer.inventario.KardexDTO;
import com.helmer.inventario.domain.KardexDomain;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class KardexDtoMapper {

    private final CepaDtoMapper cepaDtoMapper;

    public KardexDtoMapper(CepaDtoMapper cepaDtoMapper) {
        this.cepaDtoMapper = cepaDtoMapper;
    }

    public KardexDTO toDto(KardexDomain domain) {
        if (domain == null) {
            return null;
        }

        return KardexDTO.builder()
                .idkardex(domain.getIdkardex())
                .lote(domain.getLote())
                .idop(domain.getIdop())
                .cepa(cepaDtoMapper.toDto(domain.getCepa()))
                .iddetalle(domain.getIddetalle())
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .cantidad(domain.getCantidad())
                .tipoKardex(domain.getTipoKardex() != null ? domain.getTipoKardex().name() : null)
                .fechavencimiento(domain.getFechavencimiento())
                .fechamaximadespacho(domain.getFechamaximadespacho())
                .build();
    }
}
