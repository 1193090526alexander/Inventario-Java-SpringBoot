package com.helmer.inventario.InventarioApi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * InventarioApi actúa como Resource Server: no gestiona login, solo valida los
 * JWT que emite Keycloak (issuer-uri en application.properties) y autoriza según
 * los realm roles del token. Keycloak expone los roles del realm bajo el claim
 * "realm_access.roles", por eso se necesita un converter propio en vez del que
 * trae Spring por defecto.
 *
 * Roles:
 *  - ADMIN: puede todo.
 *  - USUARIO: solo lectura (GET) en cualquier endpoint.
 *  - CLIENTE: persona de una finca (usuario creado vía /Api/v1/usuariofinca).
 *    Lectura igual que USUARIO, más POST /Api/v1/pedido — pero SIEMPRE
 *    restringido a su propia finca; ese aislamiento no se puede expresar
 *    aquí (depende del idcliente que traiga el body/URL) y se aplica en los
 *    controllers de pedido/sede/cepacliente con {@link ContextoUsuarioActual}.
 *  - PRODUCCION: empleado de la empresa (usuario creado vía /Api/v1/empleado)
 *    encerrado en Demanda + Producción, igual de acotado que CLIENTE pero
 *    para esos dos módulos: lee/escribe demanda, producción, profesional,
 *    método de producción y fase, más lectura de cliente/pedido para poder
 *    mostrar nombres en pantalla.
 *  - CALIDAD: empleado de la empresa encerrado en Calidad (lectura/escritura)
 *    + Kardex (SOLO lectura, tal como se pidió), más lectura de producción,
 *    tipo de análisis, cliente y cepa para poder mostrar nombres en pantalla.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * En dev apunta al Vite local; en producción DEBE sobrescribirse con el
     * dominio real del frontend (variable de entorno FRONTEND_ORIGIN), o
     * cualquier despliegue fuera de localhost queda bloqueado por CORS.
     */
    @Value("${frontend.origin:http://localhost:5173}")
    private String frontendOrigin;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/Api/v1/pedido").hasAnyRole("ADMIN", "CLIENTE")
                        // El cliente confirma, desde su propio pedido, que ya lo recibió — el
                        // aislamiento a "solo su propia finca" lo aplica el @PreAuthorize del
                        // controller (ContextoUsuarioActual.puedeAccederAFincaDelPedido), esto
                        // solo abre la puerta a nivel de rol.
                        .requestMatchers(HttpMethod.PATCH, "/Api/v1/pedido/*/confirmar-recibido").hasAnyRole("ADMIN", "CLIENTE")
                        // CLIENTE solo puede ver sus pedidos y lo minimo necesario para crear uno
                        // (sus sedes y sus cepas asignadas); el resto del catalogo/administracion
                        // queda fuera de su alcance, incluso a nivel de API. PRODUCCION también
                        // necesita leer pedidos (Demanda los muestra), por eso comparte la regla.
                        .requestMatchers(HttpMethod.GET,
                                "/Api/v1/pedido", "/Api/v1/pedido/**",
                                "/Api/v1/sede/cliente/**",
                                "/Api/v1/cepacliente/cliente/**"
                        ).hasAnyRole("ADMIN", "USUARIO", "CLIENTE", "PRODUCCION")
                        // Self-service: cualquier usuario de una empresa consulta sus propios
                        // módulos habilitados (el idempresa sale de su token, ver
                        // ContextoUsuarioActual.idempresaDelToken()), antes de la regla de
                        // /Api/v1/empresa/** que exige SUPERADMIN para todo lo demás.
                        .requestMatchers(HttpMethod.GET, "/Api/v1/empresa/mis-modulos").hasAnyRole("ADMIN", "USUARIO", "CLIENTE", "PRODUCCION", "CALIDAD")
                        // Igual que arriba, pero para el logo/color de marca: cualquier rol
                        // acotado (CLIENTE/PRODUCCION/CALIDAD) también ve la identidad visual de
                        // SU empresa (la resuelve ContextoUsuarioActual.idempresaEfectiva()).
                        .requestMatchers(HttpMethod.GET, "/Api/v1/configuracionempresa").hasAnyRole("ADMIN", "USUARIO", "CLIENTE", "PRODUCCION", "CALIDAD")
                        .requestMatchers("/Api/v1/empresa/**").hasRole("SUPERADMIN")

                        // --- PRODUCCION: encerrado en Demanda + Producción ---
                        .requestMatchers(HttpMethod.GET, "/Api/v1/cliente").hasAnyRole("ADMIN", "USUARIO", "PRODUCCION", "CALIDAD")
                        .requestMatchers(HttpMethod.GET, "/Api/v1/cepa").hasAnyRole("ADMIN", "USUARIO", "CALIDAD")
                        .requestMatchers(HttpMethod.GET,
                                "/Api/v1/demanda",
                                "/Api/v1/profesional",
                                "/Api/v1/metodoproduccion",
                                "/Api/v1/estadoprocesoproduccion"
                        ).hasAnyRole("ADMIN", "USUARIO", "PRODUCCION")
                        .requestMatchers(HttpMethod.POST,
                                "/Api/v1/demanda/reservar",
                                "/Api/v1/demanda/produccion",
                                "/Api/v1/metodoproduccion",
                                "/Api/v1/estadoprocesoproduccion"
                        ).hasAnyRole("ADMIN", "PRODUCCION")
                        .requestMatchers(HttpMethod.PATCH,
                                "/Api/v1/produccion/*/estado",
                                "/Api/v1/produccion/*/calidad"
                        ).hasAnyRole("ADMIN", "PRODUCCION")

                        // --- CALIDAD: encerrado en Calidad (r/w) + Kardex (solo lectura) ---
                        .requestMatchers(HttpMethod.GET, "/Api/v1/kardex").hasAnyRole("ADMIN", "USUARIO", "CALIDAD")
                        .requestMatchers(HttpMethod.GET, "/Api/v1/tipoanalisis").hasAnyRole("ADMIN", "USUARIO", "CALIDAD")
                        .requestMatchers(HttpMethod.POST, "/Api/v1/tipoanalisis").hasAnyRole("ADMIN", "CALIDAD")
                        .requestMatchers(HttpMethod.POST, "/Api/v1/produccion/*/calidad/analisis").hasAnyRole("ADMIN", "CALIDAD")
                        .requestMatchers(HttpMethod.PATCH, "/Api/v1/produccion/*/calidad/evaluar").hasAnyRole("ADMIN", "CALIDAD")

                        // Lectura de producción: PRODUCCION y CALIDAD la necesitan las dos
                        // (Demanda/Producción para trabajar la orden, Calidad para verla en sus
                        // tres pantallas), por eso comparten esta regla.
                        .requestMatchers(HttpMethod.GET, "/Api/v1/produccion", "/Api/v1/produccion/**")
                                .hasAnyRole("ADMIN", "USUARIO", "PRODUCCION", "CALIDAD")

                        // --- Despachos: a diferencia del resto de módulos, USUARIO SÍ puede
                        // escribir aquí (crear/preparar/validar despachos) — el flujo completo
                        // (responsable + segundo validador distinto) está pensado para
                        // ejecutarse entre varios empleados, no solo ADMIN. La lectura ya cae
                        // en la regla general de abajo (ADMIN, USUARIO).
                        .requestMatchers(HttpMethod.POST, "/Api/v1/despacho", "/Api/v1/despacho/*/pedido", "/Api/v1/despacho/*/lote")
                                .hasAnyRole("ADMIN", "USUARIO")
                        // Ojo: no hay ruta "/Api/v1/despacho/*/entrega" — quien confirma que el
                        // pedido llegó es el cliente, vía PATCH /Api/v1/pedido/*/confirmar-recibido
                        // (ver ConfirmarRecibidoPedidoController). Dejar un endpoint acá sería un
                        // bypass para que un empleado marque "entregado" sin que el cliente lo
                        // haya confirmado de verdad.
                        .requestMatchers(HttpMethod.PATCH,
                                "/Api/v1/despacho/detalle/*/empacado",
                                "/Api/v1/despacho/*/validar",
                                "/Api/v1/despacho/*/transporte",
                                "/Api/v1/despacho/*/cancelar"
                        ).hasAnyRole("ADMIN", "USUARIO")
                        .requestMatchers(HttpMethod.POST, "/Api/v1/empresatransportadora", "/Api/v1/empresatransportadora/*/sede")
                                .hasAnyRole("ADMIN", "USUARIO")

                        .requestMatchers(HttpMethod.GET, "/Api/v1/**").hasAnyRole("ADMIN", "USUARIO")
                        .requestMatchers("/Api/v1/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthenticationConverter())));

        return http.build();
    }

    /**
     * El frontend (InventarioFrontend, Vite en localhost:5173) llama a esta API
     * desde otro origen. Sin esto, el navegador bloquea las peticiones aunque el
     * token sea válido.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(frontendOrigin));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private JwtAuthenticationConverter keycloakAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extraerRolesDelRealm);
        return converter;
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extraerRolesDelRealm(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || realmAccess.get("roles") == null) {
            return List.of();
        }

        Collection<String> roles = (Collection<String>) realmAccess.get("roles");
        return roles.stream()
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol))
                .collect(Collectors.toList());
    }
}
