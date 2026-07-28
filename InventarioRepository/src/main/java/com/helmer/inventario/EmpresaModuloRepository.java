package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmpresaModuloRepository extends JpaRepository<EmpresaModuloEntity, UUID> {

    List<EmpresaModuloEntity> findByEmpresaIdempresa(UUID idempresa);

    void deleteByEmpresaIdempresa(UUID idempresa);

    boolean existsByEmpresaIdempresaAndModuloIn(UUID idempresa, Collection<String> modulos);
}
