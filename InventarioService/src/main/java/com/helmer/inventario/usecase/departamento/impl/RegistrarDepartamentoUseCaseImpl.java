package com.helmer.inventario.usecase.departamento.impl;

import com.helmer.inventario.DepartamentoEntity;
import com.helmer.inventario.DepartamentoRepository;
import com.helmer.inventario.PaisEntity;
import com.helmer.inventario.PaisRepository;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.mapper.departmento.DepartamentoEntityMapper;
import com.helmer.inventario.repository.RepositoryCustomException;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.departamento.RegistrarDeopartamentoUseCase;
import com.helmer.inventario.validator.departamento.DepartamentoValidator;
import org.springframework.stereotype.Service;

@Service
public class RegistrarDepartamentoUseCaseImpl implements RegistrarDeopartamentoUseCase {

    private final DepartamentoRepository departamentoRepository;
    private final DepartamentoValidator departamentoValidator;
    private final DepartamentoEntityMapper departamentoEntityMapper;
    private final PaisRepository paisRepository;


    public RegistrarDepartamentoUseCaseImpl(DepartamentoRepository departamentoRepository, DepartamentoValidator departamentoValidator, DepartamentoEntityMapper departamentoEntityMapper, PaisRepository paisRepository) {
        this.departamentoRepository = departamentoRepository;
        this.departamentoValidator = departamentoValidator;
        this.departamentoEntityMapper = departamentoEntityMapper;
        this.paisRepository = paisRepository;
    }

    @Override
    public void execute(DepartamentoDomain domain) {
        try {
            departamentoValidator.validate(domain);

            PaisEntity paisEntity = paisRepository.findByNombreIgnoreCase(domain.getPais().getNombre().trim()).orElseThrow(() -> ServiceCustomException.createBusinessException(
                    "No existe país con nombre: " + domain.getPais().getNombre(),
                    "El país seleccionado no existe"
            ));

            DepartamentoEntity  departamentoEntity = departamentoEntityMapper.toEntity(domain);
            departamentoEntity.setPais(paisEntity);
            departamentoRepository.save(departamentoEntity);

        }catch (ServiceCustomException exception) {
            throw exception;
        } catch (RepositoryCustomException exception) {
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar el departamento. Por favor intente nuevamente");
        } catch (Exception e) {
            throw ServiceCustomException.createTechnicalException(e, "No se logró registrar el departamento. Por favor intente nuevamente");
        }
    }
}
