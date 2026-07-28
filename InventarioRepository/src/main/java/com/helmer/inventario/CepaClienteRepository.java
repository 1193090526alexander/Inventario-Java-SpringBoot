package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CepaClienteRepository extends JpaRepository<CepaClienteEntity, UUID> {

    boolean existsByClienteIdclienteAndCepaIdcepa(UUID idcliente, String idcepa);

    List<CepaClienteEntity> findByClienteIdcliente(UUID idcliente);

    void deleteByCepaIdcepa(String idcepa);
}
