package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.ConfirmarRecibidoUseCase;
import com.helmer.inventario.usecase.despacho.RegistrarEntregaUseCase;
import org.springframework.stereotype.Service;

/** Paso 7 (variante cliente): el cliente confirma, desde su propio pedido,
 * que recibió lo que le despacharon — reutiliza la misma lógica de
 * {@link RegistrarEntregaUseCase} (que valida el estado DESPACHADO, marca el
 * despacho ENTREGADO y actualiza el pedido), solo que aquí el punto de
 * entrada es el pedido y no el despacho, porque el cliente nunca ve la
 * pantalla de Despachos ni conoce el idespacho. */
@Service
public class ConfirmarRecibidoUseCaseImpl implements ConfirmarRecibidoUseCase {

    private final DespachoRepository despachoRepository;
    private final RegistrarEntregaUseCase registrarEntregaUseCase;

    public ConfirmarRecibidoUseCaseImpl(DespachoRepository despachoRepository, RegistrarEntregaUseCase registrarEntregaUseCase) {
        this.despachoRepository = despachoRepository;
        this.registrarEntregaUseCase = registrarEntregaUseCase;
    }

    @Override
    public String execute(String idpedido, String usuario) {
        DespachoEntity despacho = despachoRepository.findByPedidoIdpedidoAndEstado(idpedido, EstadoDespacho.DESPACHADO)
                .orElseThrow(() -> ServiceCustomException.createBusinessException(
                        "El pedido " + idpedido + " no tiene un despacho en camino para confirmar",
                        "Este pedido todavía no está en camino, o ya confirmaste su recepción"
                ));
        return registrarEntregaUseCase.execute(despacho.getIdespacho(), usuario);
    }
}
