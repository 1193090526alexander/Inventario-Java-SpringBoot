package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmpresaTransportadoraRepository extends JpaRepository<EmpresaTransportadoraEntity, UUID> {

    List<EmpresaTransportadoraEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByEmpresaIdempresaAndNit(UUID idempresa, String nit);
}
