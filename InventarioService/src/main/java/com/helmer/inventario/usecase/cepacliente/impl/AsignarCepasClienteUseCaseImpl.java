package com.helmer.inventario.usecase.cepacliente.impl;

import com.helmer.inventario.CepaClienteEntity;
import com.helmer.inventario.CepaClienteRepository;
import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaId;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.ClienteEntity;
import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.domain.AsignarCepasClienteComando;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepacliente.AsignarCepasClienteUseCase;
import com.helmer.inventario.validator.cepacliente.CepaClienteValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AsignarCepasClienteUseCaseImpl implements AsignarCepasClienteUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(AsignarCepasClienteUseCaseImpl.class);

    private final CepaClienteRepository cepaClienteRepository;
    private final ClienteRepository clienteRepository;
    private final CepaRepository cepaRepository;
    private final CepaClienteValidator cepaClienteValidator;

    public AsignarCepasClienteUseCaseImpl(
            CepaClienteRepository cepaClienteRepository,
            ClienteRepository clienteRepository,
            CepaRepository cepaRepository,
            CepaClienteValidator cepaClienteValidator) {
        this.cepaClienteRepository = cepaClienteRepository;
        this.clienteRepository = clienteRepository;
        this.cepaRepository = cepaRepository;
        this.cepaClienteValidator = cepaClienteValidator;
    }

    @Override
    @Transactional
    public String execute(AsignarCepasClienteComando comando) {
        try {
            cepaClienteValidator.validarAsignar(comando);

            ClienteEntity clienteEntity = clienteRepository.findById(comando.getIdcliente())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un cliente con id: " + comando.getIdcliente(),
                            "El cliente indicado no existe"
                    ));

            List<CepaClienteEntity> nuevasRelaciones = new ArrayList<>();
            int omitidasPorDuplicado = 0;

            for (String idcepa : comando.getIdcepas()) {
                CepaEntity cepaEntity = cepaRepository.findById(new CepaId(clienteEntity.getEmpresa().getIdempresa(), idcepa))
                        .orElseThrow(() -> ServiceCustomException.createBusinessException(
                                "No existe una cepa con id: " + idcepa,
                                "La cepa " + idcepa + " no existe"
                        ));

                if (!cepaEntity.isEstado()) {
                    throw ServiceCustomException.createBusinessException(
                            "La cepa " + idcepa + " está inactiva y no se puede asignar",
                            "La cepa " + idcepa + " está inactiva y no se puede asignar a un cliente"
                    );
                }

                if (cepaClienteRepository.existsByClienteIdclienteAndCepaIdcepa(comando.getIdcliente(), idcepa)) {
                    omitidasPorDuplicado++;
                    continue;
                }

                CepaClienteEntity relacion = new CepaClienteEntity();
                relacion.setCliente(clienteEntity);
                relacion.setEmpresa(clienteEntity.getEmpresa());
                relacion.setCepa(cepaEntity);
                relacion.setIdcepa(cepaEntity.getIdcepa());
                nuevasRelaciones.add(relacion);
            }

            cepaClienteRepository.saveAll(nuevasRelaciones);

            String mensaje = "Se asignaron " + nuevasRelaciones.size() + " cepa(s) al cliente";
            if (omitidasPorDuplicado > 0) {
                mensaje += " (" + omitidasPorDuplicado + " ya estaban asignadas y se omitieron)";
            }
            return mensaje;
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio asignando cepas al cliente {}", comando.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró asignar las cepas al cliente. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado asignando cepas al cliente {}", comando.getIdcliente(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró asignar las cepas al cliente. Por favor intente nuevamente");
        }
    }
}
