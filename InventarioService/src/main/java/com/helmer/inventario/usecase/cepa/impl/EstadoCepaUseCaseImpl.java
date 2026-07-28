package com.helmer.inventario.usecase.cepa.impl;

import com.helmer.inventario.CepaClienteRepository;
import com.helmer.inventario.CepaEntity;
import com.helmer.inventario.CepaId;
import com.helmer.inventario.CepaRepository;
import com.helmer.inventario.domain.CambioEstadoCepaComando;
import com.helmer.inventario.domain.CepaDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.cepa.EstadoCepaUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadoCepaUseCaseImpl implements EstadoCepaUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(EstadoCepaUseCaseImpl.class);

    private final CepaRepository cepaRepository;
    private final CepaEntityMapper cepaEntityMapper;
    private final CepaClienteRepository cepaClienteRepository;

    public EstadoCepaUseCaseImpl(
            CepaRepository cepaRepository,
            CepaEntityMapper cepaEntityMapper,
            CepaClienteRepository cepaClienteRepository) {
        this.cepaRepository = cepaRepository;
        this.cepaEntityMapper = cepaEntityMapper;
        this.cepaClienteRepository = cepaClienteRepository;
    }

    @Override
    @Transactional
    public String execute(CambioEstadoCepaComando comando) {
        try {
            if (comando == null || comando.getIdcepa() == null || comando.getIdcepa().isBlank()) {
                throw ServiceCustomException.createBusinessException(
                        "El id de la cepa llegó nulo al cambiar el estado",
                        "Debe indicar la cepa a la que desea cambiar el estado"
                );
            }

            CepaEntity cepaEntity = cepaRepository.findById(new CepaId(comando.getIdempresa(), comando.getIdcepa()))
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe una cepa con id: " + comando.getIdcepa(),
                            "La cepa indicada no existe"
                    ));

            CepaDomain cepaActual = cepaEntityMapper.toDomain(cepaEntity);
            CepaDomain cepaActualizada = comando.isEstado() ? cepaActual.activar() : cepaActual.inactivar();

            CepaEntity cepaEntityActualizada = cepaEntityMapper.toEntity(cepaActualizada);
            cepaEntityActualizada.setIdempresa(cepaEntity.getIdempresa());
            cepaEntityActualizada.setEspecie(cepaEntity.getEspecie());

            cepaRepository.save(cepaEntityActualizada);

            if (!comando.isEstado()) {
                cepaClienteRepository.deleteByCepaIdcepa(comando.getIdcepa());
                return "Cepa inactivada exitosamente y se removieron sus asignaciones a clientes";
            }

            return "Cepa activada exitosamente";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            LOGGER.error("Error de repositorio cambiando estado de la cepa {}", comando != null ? comando.getIdcepa() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado de la cepa. Por favor intente nuevamente");
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cambiando estado de la cepa {}", comando != null ? comando.getIdcepa() : null, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cambiar el estado de la cepa. Por favor intente nuevamente");
        }
    }
}
