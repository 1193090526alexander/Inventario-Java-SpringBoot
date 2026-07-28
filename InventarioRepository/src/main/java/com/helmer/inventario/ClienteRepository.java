package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, UUID> {

    List<ClienteEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByNitIgnoreCase(String nit);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByCorreorepresentantelegalIgnoreCase(String correorepresentantelegal);

    boolean existsByDocumentorepresentante(String documentorepresentante);

    boolean existsByNitIgnoreCaseAndIdclienteNot(String nit, UUID idcliente);

    boolean existsByEmailIgnoreCaseAndIdclienteNot(String email, UUID idcliente);

    boolean existsByCorreorepresentantelegalIgnoreCaseAndIdclienteNot(String correorepresentantelegal, UUID idcliente);

    boolean existsByDocumentorepresentanteAndIdclienteNot(String documentorepresentante, UUID idcliente);
}
