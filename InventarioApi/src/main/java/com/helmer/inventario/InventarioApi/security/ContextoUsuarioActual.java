package com.helmer.inventario.InventarioApi.security;

import com.helmer.inventario.ClienteRepository;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.ProduccionRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Lee el rol y el claim "idcliente" del token del usuario autenticado. Un
 * usuario con rol CLIENTE solo puede ver/crear información de la finca que
 * quedó grabada en su propia cuenta de Keycloak (ver KeycloakAdminClient) —
 * no puede elegir otra finca así se la pida en la URL o en el body.
 */
@Component
public class ContextoUsuarioActual {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final ProduccionRepository produccionRepository;

    public ContextoUsuarioActual(ClienteRepository clienteRepository, PedidoRepository pedidoRepository, ProduccionRepository produccionRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.produccionRepository = produccionRepository;
    }

    /**
     * Empresa "HEXORA" creada en la migración V25 como dueña de todos los
     * datos que ya existían antes de esta funcionalidad. Se usa como
     * fallback para cuentas ADMIN/USUARIO sin claim "idempresa" (creadas
     * antes de la Fase 2) al registrar datos nuevos — mismo id fijo que usa
     * la migración.
     */
    public static final UUID HEXORA_EMPRESA_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public boolean tieneRol(String rol) {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion != null && autenticacion.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + rol));
    }

    public boolean esAdmin() {
        return tieneRol("ADMIN");
    }

    public boolean esCliente() {
        return tieneRol("CLIENTE");
    }

    /**
     * Nombre a mostrar del usuario autenticado, para registrar "quién hizo
     * esto" en acciones que no tienen un selector de persona (ej. quién
     * registró un análisis de calidad) — mismo claim que usa el frontend
     * (ver AuthContext.tsx) para no divergir entre lo que se ve y lo que
     * queda guardado.
     */
    public String nombreUsuarioActual() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacion instanceof JwtAuthenticationToken jwtAuthenticationToken)) {
            return null;
        }
        Jwt jwt = jwtAuthenticationToken.getToken();
        String nombre = jwt.getClaimAsString("preferred_username");
        return (nombre == null || nombre.isBlank()) ? jwt.getClaimAsString("given_name") : nombre;
    }

    public UUID idclienteDelToken() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacion instanceof JwtAuthenticationToken jwtAuthenticationToken)) {
            return null;
        }
        Jwt jwt = jwtAuthenticationToken.getToken();
        String idcliente = jwt.getClaimAsString("idcliente");
        return idcliente == null || idcliente.isBlank() ? null : UUID.fromString(idcliente);
    }

    /**
     * Empresa a la que pertenece el usuario autenticado (claim "idempresa",
     * ver el protocol mapper del mismo nombre en keycloak/realm-export.json).
     * Null para SUPERADMIN y para cuentas ADMIN/USUARIO que existían antes
     * de esta funcionalidad y nunca quedaron asignadas a una empresa.
     */
    public UUID idempresaDelToken() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacion instanceof JwtAuthenticationToken jwtAuthenticationToken)) {
            return null;
        }
        Jwt jwt = jwtAuthenticationToken.getToken();
        String idempresa = jwt.getClaimAsString("idempresa");
        return idempresa == null || idempresa.isBlank() ? null : UUID.fromString(idempresa);
    }

    /**
     * Empresa a nombre de la cual debe quedar/leerse cualquier dato de la
     * petición actual. Nunca es elegible por el llamador.
     * <p>
     * - ADMIN/USUARIO: sale del claim "idempresa" del token; si no lo tiene
     *   (cuenta de antes de la Fase 2), cae al fallback HEXORA.
     * - CLIENTE: nunca lleva claim "idempresa" (no forma parte de su token,
     *   ver KeycloakAdminClient.crearUsuarioFinca) — se resuelve consultando
     *   la empresa dueña de su propia finca (claim "idcliente"), para que un
     *   usuario de finca de una empresa que no sea HEXORA siga viendo sus
     *   propios datos en vez de una lista vacía.
     */
    public UUID idempresaEfectiva() {
        UUID idempresa = idempresaDelToken();
        if (idempresa != null) {
            return idempresa;
        }
        if (esCliente()) {
            UUID idclienteDelToken = idclienteDelToken();
            if (idclienteDelToken != null) {
                return clienteRepository.findById(idclienteDelToken)
                        .map(cliente -> cliente.getEmpresa().getIdempresa())
                        .orElse(HEXORA_EMPRESA_ID);
            }
        }
        return HEXORA_EMPRESA_ID;
    }

    /**
     * Empresa (para ADMIN/USUARIO de una empresa registrada) o HEXORA (para
     * cuentas de antes de esta funcionalidad — ver {@link #idempresaEfectiva()})
     * a nombre de la cual actúa esta petición, comparada contra la empresa
     * dueña del recurso que se quiere leer/modificar. SUPERADMIN no llama
     * estos endpoints (SecurityConfig los deja solo para ADMIN/USUARIO), así
     * que no hace falta un caso especial acá.
     */
    public boolean puedeAccederAEmpresa(UUID idempresaDelRecurso) {
        return idempresaEfectiva().equals(idempresaDelRecurso);
    }

    /**
     * Igual que {@link #puedeAccederAEmpresa(UUID)} pero resolviendo la
     * empresa a partir de un cliente (finca) — para los endpoints cuyo único
     * parámetro es un idcliente (sedes, cepas asignadas, usuarios de finca,
     * editar/bloquear/cambiar estado del cliente). Si el cliente no existe,
     * deja pasar: el use case de abajo va a fallar igual con su propio "no
     * existe", que es el mensaje correcto en ese caso.
     */
    public boolean puedeAccederAEmpresaDelCliente(UUID idcliente) {
        return clienteRepository.findById(idcliente)
                .map(cliente -> puedeAccederAEmpresa(cliente.getEmpresa().getIdempresa()))
                .orElse(true);
    }

    /** Igual que {@link #puedeAccederAEmpresaDelCliente(UUID)} pero para un pedido. */
    public boolean puedeAccederAEmpresaDelPedido(String idpedido) {
        return pedidoRepository.findById(idpedido)
                .map(pedido -> puedeAccederAEmpresa(pedido.getEmpresa().getIdempresa()))
                .orElse(true);
    }

    /** Igual que {@link #puedeAccederAEmpresaDelCliente(UUID)} pero para una producción (OP). */
    public boolean puedeAccederAEmpresaDeLaProduccion(String idop) {
        return produccionRepository.findById(idop)
                .map(produccion -> puedeAccederAEmpresa(produccion.getEmpresa().getIdempresa()))
                .orElse(true);
    }

    /**
     * ADMIN puede acceder a cualquier finca. CLIENTE solo a la que quedó
     * grabada en su propio token — así el idcliente que venga en la URL o en
     * el body nunca es suficiente por sí solo para ver/pedir a nombre de otra
     * finca. USUARIO no debería llamar estos endpoints scoped-a-finca, pero
     * si lo hace, se le trata igual que a un CLIENTE sin finca asignada.
     */
    public boolean puedeAccederAFinca(UUID idcliente) {
        if (esAdmin()) {
            return true;
        }
        UUID idclienteDelToken = idclienteDelToken();
        return idclienteDelToken != null && idclienteDelToken.equals(idcliente);
    }

    /**
     * Como {@link #puedeAccederAFinca(UUID)} pero resolviendo la finca a
     * partir de un pedido — para endpoints cuyo único parámetro es un
     * idpedido y donde un CLIENTE solo puede actuar si el pedido es de su
     * propia finca (ej. confirmar que recibió su propio pedido). Si el
     * pedido no existe, deja pasar: el use case de abajo falla igual con su
     * propio "no existe", que es el mensaje correcto en ese caso.
     */
    public boolean puedeAccederAFincaDelPedido(String idpedido) {
        return pedidoRepository.findById(idpedido)
                // Una reserva interna (sin cliente, a cargo de un empleado) no
                // pertenece a ninguna finca: nunca es accesible por esta vía.
                .map(pedido -> pedido.getCliente() != null && puedeAccederAFinca(pedido.getCliente().getIdcliente()))
                .orElse(true);
    }

    /**
     * Punto único donde se decide "a nombre de qué finca actúa esta petición".
     * Un CLIENTE nunca puede elegir la finca (se ignora lo que haya pedido y
     * se usa siempre la de su token); ADMIN/USUARIO sí pueden pedir por una
     * finca específica (o ninguna, para ver/listar todo). Reemplaza el
     * if/ternario duplicado que antes vivía en cada controller.
     */
    public UUID idclienteEfectivo(UUID idclienteSolicitado) {
        return esCliente() ? idclienteDelToken() : idclienteSolicitado;
    }
}
