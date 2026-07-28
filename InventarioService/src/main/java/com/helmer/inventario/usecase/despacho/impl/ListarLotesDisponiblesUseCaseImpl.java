package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetalleDespachoLoteRepository;
import com.helmer.inventario.DetalleDespachoRepository;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.TipoKardex;
import com.helmer.inventario.domain.DetalleDespachoLoteDomain;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.ListarLotesDisponiblesUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListarLotesDisponiblesUseCaseImpl implements ListarLotesDisponiblesUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListarLotesDisponiblesUseCaseImpl.class);

    private final DetalleDespachoRepository detalleDespachoRepository;
    private final KardexRepository kardexRepository;
    private final DetalleDespachoLoteRepository detalleDespachoLoteRepository;

    public ListarLotesDisponiblesUseCaseImpl(
            DetalleDespachoRepository detalleDespachoRepository,
            KardexRepository kardexRepository,
            DetalleDespachoLoteRepository detalleDespachoLoteRepository) {
        this.detalleDespachoRepository = detalleDespachoRepository;
        this.kardexRepository = kardexRepository;
        this.detalleDespachoLoteRepository = detalleDespachoLoteRepository;
    }

    @Override
    public List<DetalleDespachoLoteDomain> execute(UUID iddetalledespacho) {
        try {
            DetalleDespachoEntity detalle = detalleDespachoRepository.findById(iddetalledespacho)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un detalle de despacho con id: " + iddetalledespacho,
                            "El detalle indicado no existe"
                    ));

            List<KardexEntity> reservados = kardexRepository.findByDetalleIddetalleAndTipoKardex(
                    detalle.getDetallePedido().getIddetalle(), TipoKardex.RESERVADO);

            return reservados.stream()
                    .map(kardex -> {
                        Integer yaComprometido = detalleDespachoLoteRepository.sumCantidadAsignadaByKardexIdkardex(kardex.getIdkardex());
                        int disponible = kardex.getCantidad() - (yaComprometido == null ? 0 : yaComprometido);
                        return DetalleDespachoLoteDomain.builder()
                                .idkardex(kardex.getIdkardex())
                                .lote(kardex.getLote())
                                .idcepa(kardex.getProduccion().getIdcepa())
                                .cantidadasignada(disponible)
                                .build();
                    })
                    .filter(lote -> lote.getCantidadasignada() > 0)
                    .toList();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado listando lotes disponibles para el detalle {}", iddetalledespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los lotes disponibles");
        }
    }
}
