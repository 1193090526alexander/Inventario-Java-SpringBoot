package com.helmer.inventario.usecase.empresa.impl;

import com.helmer.inventario.EmpresaEntity;
import com.helmer.inventario.EmpresaModuloEntity;
import com.helmer.inventario.EmpresaModuloRepository;
import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.domain.EmpresaDomain;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.empresa.ListarEmpresaUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ListarEmpresaUseCaseImpl implements ListarEmpresaUseCase {

    private final EmpresaRepository empresaRepository;
    private final EmpresaModuloRepository empresaModuloRepository;

    public ListarEmpresaUseCaseImpl(EmpresaRepository empresaRepository, EmpresaModuloRepository empresaModuloRepository) {
        this.empresaRepository = empresaRepository;
        this.empresaModuloRepository = empresaModuloRepository;
    }

    @Override
    public List<EmpresaDomain> execute(Optional<EmpresaDomain> domain) {
        try {
            List<EmpresaEntity> empresas = empresaRepository.findAll();

            Map<UUID, List<String>> modulosPorEmpresa = empresaModuloRepository.findAll().stream()
                    .collect(Collectors.groupingBy(
                            m -> m.getEmpresa().getIdempresa(),
                            Collectors.mapping(EmpresaModuloEntity::getModulo, Collectors.toList())
                    ));

            return empresas.stream()
                    .map(entity -> new EmpresaDomain(
                            entity.getIdempresa(),
                            entity.getNombre(),
                            entity.isActivo(),
                            modulosPorEmpresa.getOrDefault(entity.getIdempresa(), List.of())
                    ))
                    .toList();
        } catch (Exception exception) {
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de empresas");
        }
    }
}
