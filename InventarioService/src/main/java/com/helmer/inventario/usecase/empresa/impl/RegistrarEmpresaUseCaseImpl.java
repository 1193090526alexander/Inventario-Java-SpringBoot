package com.helmer.inventario.usecase.empresa.impl;

import com.helmer.inventario.ConfiguracionEmpresaEntity;
import com.helmer.inventario.ConfiguracionEmpresaRepository;
import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaModuloEntity;
import com.helmer.inventario.EmpresaModuloRepository;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.EstadoProduccionEntity;
import com.helmer.inventario.EstadoProduccionRepository;
import com.helmer.inventario.domain.RegistroEmpresaDomain;
import com.helmer.inventario.integracion.keycloak.KeycloakAdminClient;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.RegistrarEmpresaUseCase;
import com.helmer.inventario.validator.empresa.EmpresaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrarEmpresaUseCaseImpl implements RegistrarEmpresaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEmpresaUseCaseImpl.class);

    /** Catálogo de estados de pedido con el que debe nacer toda empresa
     * nueva — mismos nombres que V3__seed_estadopedido.sql + V14 (que agregó
     * EN_PRODUCCION) + V31 (que agregó EN_CALIDAD/DISPONIBLE/EN_DESPACHO,
     * el ciclo de vida por línea de pedido), pero ahora por-empresa en vez
     * de global. */
    private static final List<String> ESTADOS_PEDIDO_POR_DEFECTO = List.of(
            "PENDIENTE", "EN_PROCESO", "EN_PRODUCCION", "EN_CALIDAD", "DISPONIBLE", "EN_DESPACHO", "ENVIADO", "ENTREGADO", "CANCELADO"
    );

    /** Catálogo de estados de producción con el que debe nacer toda empresa
     * nueva — mismos nombres que V9__seed_estadoproduccion.sql + V13 (que
     * renombró PENDIENTE a SIN_INICIAR), ahora por-empresa. */
    private static final List<String> ESTADOS_PRODUCCION_POR_DEFECTO = List.of(
            "SIN_INICIAR", "EN_PROCESO", "TERMINADA", "CANCELADA"
    );

    private final EmpresaRepository empresaRepository;
    private final EmpresaModuloRepository empresaModuloRepository;
    private final ConfiguracionEmpresaRepository configuracionEmpresaRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final EstadoProduccionRepository estadoProduccionRepository;
    private final EmpresaValidator empresaValidator;
    private final KeycloakAdminClient keycloakAdminClient;

    public RegistrarEmpresaUseCaseImpl(
            EmpresaRepository empresaRepository,
            EmpresaModuloRepository empresaModuloRepository,
            ConfiguracionEmpresaRepository configuracionEmpresaRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            EstadoProduccionRepository estadoProduccionRepository,
            EmpresaValidator empresaValidator,
            KeycloakAdminClient keycloakAdminClient) {
        this.empresaRepository = empresaRepository;
        this.empresaModuloRepository = empresaModuloRepository;
        this.configuracionEmpresaRepository = configuracionEmpresaRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.estadoProduccionRepository = estadoProduccionRepository;
        this.empresaValidator = empresaValidator;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Override
    @Transactional
    public String execute(RegistroEmpresaDomain domain) {
        try {
            empresaValidator.validarRegistro(domain);

            EmpresaEntity empresaEntity = new EmpresaEntity();
            empresaEntity.setNombre(domain.getNombreEmpresa().trim());
            empresaEntity.setActivo(true);
            empresaEntity = empresaRepository.save(empresaEntity);

            for (String modulo : domain.getModulos()) {
                EmpresaModuloEntity moduloEntity = new EmpresaModuloEntity();
                moduloEntity.setEmpresa(empresaEntity);
                moduloEntity.setModulo(modulo);
                empresaModuloRepository.save(moduloEntity);
            }

            ConfiguracionEmpresaEntity configuracionEntity = new ConfiguracionEmpresaEntity();
            configuracionEntity.setIdempresa(empresaEntity.getIdempresa());
            configuracionEntity.setLitrosporlote(0);
            configuracionEntity.setNombreempresa(empresaEntity.getNombre());
            configuracionEmpresaRepository.save(configuracionEntity);

            sembrarEstadosPorDefecto(empresaEntity);

            keycloakAdminClient.crearUsuarioAdminEmpresa(empresaEntity.getIdempresa(), domain);

            return "Empresa " + empresaEntity.getNombre() + " registrada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando empresa", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la empresa. Por favor intente nuevamente");
        }
    }

    /**
     * Pedido y producción arrancan su ciclo de vida buscando un estado por
     * nombre fijo (PENDIENTE/SIN_INICIAR/EN_PRODUCCION, ver
     * RegistrarPedidoUseCaseImpl y RegistrarProduccionUseCaseImpl) filtrado
     * por la empresa del cliente. Sin esto, toda empresa nueva nace sin poder
     * registrar pedidos ni producción.
     */
    private void sembrarEstadosPorDefecto(EmpresaEntity empresaEntity) {
        for (String nombre : ESTADOS_PEDIDO_POR_DEFECTO) {
            EstadoPedidoEntity estado = new EstadoPedidoEntity();
            estado.setEmpresa(empresaEntity);
            estado.setNombre(nombre);
            estadoPedidoRepository.save(estado);
        }
        for (String nombre : ESTADOS_PRODUCCION_POR_DEFECTO) {
            EstadoProduccionEntity estado = new EstadoProduccionEntity();
            estado.setEmpresa(empresaEntity);
            estado.setNombre(nombre);
            estadoProduccionRepository.save(estado);
        }
    }
}
