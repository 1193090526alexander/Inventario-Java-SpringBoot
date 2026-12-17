package com.helmer.inventario.usecase.pedido.impl;

import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaId;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.SedeRepository;
import com.helmer.inventario.domain.DetallePedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;
import com.helmer.inventario.mapper.pedido.PedidoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.pedido.RegistrarPedidoUseCase;
import com.helmer.inventario.validator.pedido.PedidoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
public class RegistrarPedidoUseCaseImpl implements RegistrarPedidoUseCase {

    private static final String PREFIJO_PEDIDO = "P";
    private static final int LONGITUD_CONSECUTIVO = 4;
    private static final String ESTADO_INICIAL = "PENDIENTE";

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarPedidoUseCaseImpl.class);

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final SedeRepository sedeRepository;
    private final CepaRepository cepaRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final EmpresaRepository empresaRepository;
    private final PedidoValidator pedidoValidator;
    private final PedidoEntityMapper pedidoEntityMapper;

    public RegistrarPedidoUseCaseImpl(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            SedeRepository sedeRepository,
            CepaRepository cepaRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            EmpresaRepository empresaRepository,
            PedidoValidator pedidoValidator,
            PedidoEntityMapper pedidoEntityMapper) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.sedeRepository = sedeRepository;
        this.cepaRepository = cepaRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.empresaRepository = empresaRepository;
        this.pedidoValidator = pedidoValidator;
        this.pedidoEntityMapper = pedidoEntityMapper;
    }

    @Override
    @Transactional
    public String execute(PedidoDomain domain) {
        try {
            pedidoValidator.validarCrear(domain);

            boolean esReservaInterna = domain.getIdcliente() == null;

            ClienteEntity clienteEntity = null;
            SedeEntity sedeEntity = null;
            EmpresaEntity empresaEntity;

            if (esReservaInterna) {
                empresaEntity = empresaRepository.findById(domain.getIdempresa())
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe una empresa con id: " + domain.getIdempresa(),
                                "La empresa indicada no existe"
                        ));
            } else {
                clienteEntity = clienteRepository.findById(domain.getIdcliente())
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe un cliente con id: " + domain.getIdcliente(),
                                "El cliente indicado no existe"
                        ));
                sedeEntity = sedeRepository.findById(domain.getSede().getIdsede())
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe una sede con id: " + domain.getSede().getIdsede(),
                                "La sede seleccionada no existe"
                        ));
                empresaEntity = clienteEntity.getEmpresa();
            }

            EstadoPedidoEntity estadoInicial = estadoPedidoRepository.findByEmpresaIdempresaAndNombreIgnoreCase(empresaEntity.getIdempresa(), ESTADO_INICIAL)
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe el estado de pedido inicial '" + ESTADO_INICIAL + "'. Verifique la siembra de datos en estadopedido"
                    ));

            PedidoEntity pedidoEntity = pedidoEntityMapper.toEntity(domain);
            pedidoEntity.setIdpedido(generarSiguienteIdPedido());
            pedidoEntity.setCliente(clienteEntity);
            pedidoEntity.setSede(sedeEntity);
            pedidoEntity.setIdempleado(domain.getIdempleado());
            pedidoEntity.setEstadoPedido(estadoInicial);
            pedidoEntity.setEmpresa(empresaEntity);

            List<DetallePedidoEntity> detalleEntities = new ArrayList<>();
            for (DetallePedidoDomain detalleDomain : domain.getDetalles()) {
                CepaEntity cepaEntity = cepaRepository.findById(new CepaId(empresaEntity.getIdempresa(), detalleDomain.getCepa().getIdcepa()))
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe una cepa con id: " + detalleDomain.getCepa().getIdcepa(),
                                "Una de las cepas indicadas no existe"
                        ));

                DetallePedidoEntity detalleEntity = new DetallePedidoEntity();
                detalleEntity.setPedido(pedidoEntity);
                detalleEntity.setEmpresa(empresaEntity);
                detalleEntity.setCepa(cepaEntity);
                detalleEntity.setIdcepa(cepaEntity.getIdcepa());
                detalleEntity.setCantidad(detalleDomain.getCantidad());
                detalleEntity.setEstadoDetallePedido(estadoInicial);
                detalleEntities.add(detalleEntity);
            }
            pedidoEntity.setDetalles(detalleEntities);

            pedidoRepository.save(pedidoEntity);

            return "Pedido registrado exitosamente con el id " + pedidoEntity.getIdpedido();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el pedido. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el pedido. Por favor intente nuevamente");
        }
    }

    /**
     * idpedido no lo genera la base de datos: es un consecutivo propio del
     * negocio que reinicia cada año (P26-0001, P26-0002, ... y el próximo año
     * vuelve a P27-0001). Se calcula en Java a partir del máximo existente
     * para ese año específico, igual que se hace con el id de Cepa.
     */
    private String generarSiguienteIdPedido() {
        String anio = String.format("%02d", Year.now().getValue() % 100);
        String prefijoConAnio = PREFIJO_PEDIDO + anio + "-";

        int siguienteConsecutivo = pedidoRepository.obtenerIdsConPrefijo(prefijoConAnio).stream()
                .mapToInt(id -> Integer.parseInt(id.substring(prefijoConAnio.length())))
                .max()
                .orElse(0) + 1;

        return prefijoConAnio + String.format("%0" + LONGITUD_CONSECUTIVO + "d", siguienteConsecutivo);
    }
}
