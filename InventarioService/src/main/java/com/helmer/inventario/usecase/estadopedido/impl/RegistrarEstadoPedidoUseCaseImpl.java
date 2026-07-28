package com.helmer.inventario.usecase.estadopedido.impl;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.mapper.estadopedido.EstadoPedidoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.estadopedido.RegistrarEstadoPedidoUseCase;
import com.helmer.inventario.validator.estadopedido.EstadoPedidoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistrarEstadoPedidoUseCaseImpl implements RegistrarEstadoPedidoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEstadoPedidoUseCaseImpl.class);

    private final EstadoPedidoRepository estadoPedidoRepository;
    private final EmpresaRepository empresaRepository;
    private final EstadoPedidoValidator estadoPedidoValidator;
    private final EstadoPedidoEntityMapper estadoPedidoEntityMapper;

    public RegistrarEstadoPedidoUseCaseImpl(
            EstadoPedidoRepository estadoPedidoRepository,
            EmpresaRepository empresaRepository,
            EstadoPedidoValidator estadoPedidoValidator,
            EstadoPedidoEntityMapper estadoPedidoEntityMapper) {
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.empresaRepository = empresaRepository;
        this.estadoPedidoValidator = estadoPedidoValidator;
        this.estadoPedidoEntityMapper = estadoPedidoEntityMapper;
    }

    @Override
    @Transactional
    public String execute(EstadoPedidoDomain domain, UUID idempresa) {
        try {
            estadoPedidoValidator.validarCrear(domain);

            EstadoPedidoEntity estadoPedidoEntity = estadoPedidoEntityMapper.toEntity(domain);
            estadoPedidoEntity.setEmpresa(empresaRepository.getReferenceById(idempresa));
            estadoPedidoRepository.save(estadoPedidoEntity);

            return "Estado de pedido registrado exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio registrando estado de pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el estado de pedido. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando estado de pedido", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el estado de pedido. Por favor intente nuevamente");
        }
    }
}
