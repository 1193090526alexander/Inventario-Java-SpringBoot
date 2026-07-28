package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.domain.CrearDespachoComando;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.CrearDespachoUseCase;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.Date;

/**
 * Paso 1 del flujo de despachos: solo captura responsable y fecha estimada.
 * La dirección de envío NO se pide aquí — el despacho todavía no tiene
 * pedido/cliente asignado en este punto; se copia de la Sede del pedido en
 * AsignarPedidoADespachoUseCaseImpl (Paso 2). Nace en BORRADOR.
 */
@Service
public class CrearDespachoUseCaseImpl implements CrearDespachoUseCase {

    private static final String PREFIJO = "DESP";
    private static final int LONGITUD_CONSECUTIVO = 6;

    private static final Logger LOGGER = LoggerFactory.getLogger(CrearDespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final EmpresaRepository empresaRepository;
    private final DespachoValidator despachoValidator;

    public CrearDespachoUseCaseImpl(DespachoRepository despachoRepository, EmpresaRepository empresaRepository, DespachoValidator despachoValidator) {
        this.despachoRepository = despachoRepository;
        this.empresaRepository = empresaRepository;
        this.despachoValidator = despachoValidator;
    }

    @Override
    @Transactional
    public String execute(CrearDespachoComando comando) {
        try {
            despachoValidator.validarCrear(comando);

            DespachoEntity entity = new DespachoEntity();
            entity.setIdespacho(generarSiguienteId());
            entity.setEstado(EstadoDespacho.BORRADOR);
            entity.setFechaestimada(comando.getFechaestimada());
            entity.setCantidadtotalpendiente(0);
            entity.setCantidadtotalconfirmada(0);
            entity.setIdresponsable(comando.getIdresponsable());
            entity.setFechacreacion(new Date());
            entity.setCreadopor(comando.getCreadopor());
            entity.setEmpresa(empresaRepository.getReferenceById(comando.getIdempresa()));

            // pedido y direccionEnvio quedan sin asignar todavía (Paso 2 los
            // completa, ver AsignarPedidoADespachoUseCaseImpl).
            despachoRepository.save(entity);

            return "Despacho creado exitosamente con el id " + entity.getIdespacho();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado creando despacho", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró crear el despacho. Por favor intente nuevamente");
        }
    }

    private String generarSiguienteId() {
        String anio = String.format("%02d", Year.now().getValue() % 100);
        String prefijoConAnio = PREFIJO + anio + "-";

        int siguienteConsecutivo = despachoRepository.obtenerIdsConPrefijo(prefijoConAnio).stream()
                .mapToInt(id -> Integer.parseInt(id.substring(prefijoConAnio.length())))
                .max()
                .orElse(0) + 1;

        return prefijoConAnio + String.format("%0" + LONGITUD_CONSECUTIVO + "d", siguienteConsecutivo);
    }
}
