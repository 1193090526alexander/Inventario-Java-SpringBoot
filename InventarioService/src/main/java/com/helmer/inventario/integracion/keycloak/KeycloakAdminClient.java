package com.helmer.inventario.integracion.keycloak;

import com.helmer.inventario.domain.EmpleadoDomain;
import com.helmer.inventario.domain.EmpleadoResumenDomain;
import com.helmer.inventario.domain.ProfesionalDomain;
import com.helmer.inventario.domain.RegistroEmpresaDomain;
import com.helmer.inventario.domain.UsuarioFincaDomain;
import com.helmer.inventario.domain.UsuarioFincaResumenDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Habla directamente con la Admin REST API de Keycloak para crear las
 * cuentas de "usuario de finca" (rol CLIENTE). InventarioApi se autentica
 * ante Keycloak como el client de servicio "inventario-api-admin"
 * (client_credentials) — nunca con credenciales de un administrador humano.
 * Ver keycloak/realm-export.json y keycloak/grant-service-account-roles.sh.
 */
@Component
public class KeycloakAdminClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakAdminClient.class);
    private static final String ROL_CLIENTE = "CLIENTE";
    private static final String ROL_ADMIN = "ADMIN";

    private final RestClient restClient;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakAdminClient(
            @Value("${keycloak.admin.base-url}") String baseUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client.secret}") String clientSecret) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public void crearUsuarioFinca(UsuarioFincaDomain datos) {
        String token = obtenerTokenDeServicio();
        String idUsuarioNuevo = crearUsuarioKeycloak(token, datos);
        asignarRol(token, ROL_CLIENTE, idUsuarioNuevo);
    }

    /**
     * Crea en Keycloak el primer usuario ADMIN de una empresa registrada por
     * un SUPERADMIN, con el atributo "idempresa" (mismo mecanismo que
     * "idcliente" para las fincas — ver el protocol mapper "idempresa" en
     * keycloak/realm-export.json). No lleva cédula/teléfono: a diferencia de
     * un usuario de finca, este es un ADMIN normal, solo que acotado a su
     * empresa por el claim del token.
     */
    public void crearUsuarioAdminEmpresa(UUID idempresa, RegistroEmpresaDomain datos) {
        String token = obtenerTokenDeServicio();
        String idUsuarioNuevo = crearUsuarioAdminEmpresaKeycloak(token, idempresa, datos);
        asignarRol(token, ROL_ADMIN, idUsuarioNuevo);
    }

    /**
     * Crea un empleado interno de una empresa (rol USUARIO, PRODUCCION o
     * CALIDAD — ver EmpleadoValidator.ROLES_VALIDOS) con el mismo atributo
     * "idempresa" que usa el ADMIN de la empresa, para que su token traiga
     * el claim y ContextoUsuarioActual lo resuelva igual que a un ADMIN/USUARIO
     * de esa empresa.
     */
    public void crearUsuarioEmpleado(UUID idempresa, EmpleadoDomain datos) {
        String token = obtenerTokenDeServicio();
        String idUsuarioNuevo = crearUsuarioEmpleadoKeycloak(token, idempresa, datos);
        asignarRol(token, datos.getRol(), idUsuarioNuevo);
    }

    /**
     * Usuarios de Keycloak (rol CLIENTE) cuyo atributo idcliente coincide con
     * la finca indicada. Se usa para que un ADMIN revise quién tiene acceso a
     * una finca antes de editarla.
     */
    public List<UsuarioFincaResumenDomain> listarUsuariosPorFinca(UUID idcliente) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = buscarUsuariosPorAtributo(token, "idcliente", idcliente);
            return usuarios.stream().map(this::mapearUsuarioResumen).toList();
        } catch (Exception exception) {
            LOGGER.error("No se logró listar los usuarios de la finca {}", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los usuarios de la finca");
        }
    }

    /**
     * Todos los usuarios de Keycloak cuyo atributo idempresa coincide con la
     * empresa indicada (incluye al ADMIN original de la empresa, no solo a
     * los empleados creados desde /Api/v1/empleado). Para cada uno se hace
     * una llamada extra a role-mappings/realm porque la búsqueda por atributo
     * no devuelve los roles asignados.
     */
    public List<EmpleadoResumenDomain> listarEmpleadosPorEmpresa(UUID idempresa) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = buscarUsuariosPorAtributo(token, "idempresa", idempresa);
            return usuarios.stream().map(usuario -> mapearEmpleadoResumen(token, usuario)).toList();
        } catch (Exception exception) {
            LOGGER.error("No se logró listar los empleados de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar los empleados de la empresa");
        }
    }

    /**
     * Consulta la Admin REST API por usuarios cuyo atributo custom
     * (idcliente para fincas, idempresa para empresas) tenga el valor dado.
     * Sintaxis de búsqueda por atributo: GET /users?q=atributo:valor.
     */
    private List<Map<String, Object>> buscarUsuariosPorAtributo(String token, String nombreAtributo, Object valor) {
        List<Map<String, Object>> usuarios = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/admin/realms/{realm}/users")
                        .queryParam("q", nombreAtributo + ":" + valor)
                        .build(realm))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                });
        return usuarios == null ? List.of() : usuarios;
    }

    /**
     * Habilita o deshabilita en Keycloak a TODOS los usuarios de una finca de
     * una sola vez. Un usuario deshabilitado no puede iniciar sesión aunque
     * conozca su contraseña — así se aplica el bloqueo de cartera.
     */
    public void cambiarEstadoUsuariosDeFinca(UUID idcliente, boolean habilitado) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = buscarUsuariosPorAtributo(token, "idcliente", idcliente);
            cambiarEstadoUsuarios(token, usuarios, habilitado);
        } catch (Exception exception) {
            LOGGER.error("No se logró cambiar el estado de los usuarios de la finca {} en Keycloak", idcliente, exception);
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "El bloqueo de cartera se guardó, pero no se logró actualizar el acceso de los usuarios en Keycloak"
            );
        }
    }

    /**
     * Habilita o deshabilita en Keycloak a TODOS los usuarios de una empresa
     * de una sola vez (mismo mecanismo que el bloqueo de cartera por finca,
     * pero buscando por el atributo "idempresa"). Se usa cuando un SUPERADMIN
     * activa/desactiva una empresa registrada.
     */
    public void cambiarEstadoUsuariosDeEmpresa(UUID idempresa, boolean habilitado) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = buscarUsuariosPorAtributo(token, "idempresa", idempresa);
            cambiarEstadoUsuarios(token, usuarios, habilitado);
        } catch (Exception exception) {
            LOGGER.error("No se logró cambiar el estado de los usuarios de la empresa {} en Keycloak", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "El estado de la empresa se guardó, pero no se logró actualizar el acceso de sus usuarios en Keycloak"
            );
        }
    }

    private void cambiarEstadoUsuarios(String token, List<Map<String, Object>> usuarios, boolean habilitado) {
        for (Map<String, Object> usuario : usuarios) {
            restClient.put()
                    .uri("/admin/realms/{realm}/users/{id}", realm, usuario.get("id"))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(Map.of("enabled", habilitado))
                    .retrieve()
                    .toBodilessEntity();
        }
    }

    /**
     * Usuarios de Keycloak con el rol dado (ADMIN o USUARIO), para elegir el
     * "profesional" que ejecuta una producción. Usa el endpoint de "role
     * members" de la Admin REST API en vez del filtro por atributo
     * "idcliente" que usan las fincas: ADMIN/USUARIO no tienen ese atributo.
     *
     * @deprecated no filtra por empresa (mezclaría profesionales de otros
     * tenants); usar {@link #listarProfesionalesPorEmpresa(UUID, Set)}.
     */
    @Deprecated
    public List<ProfesionalDomain> listarUsuariosPorRol(String rol) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = restClient.get()
                    .uri("/admin/realms/{realm}/roles/{rol}/users", realm, rol)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });

            if (usuarios == null) {
                return List.of();
            }
            return usuarios.stream().map(this::mapearProfesional).toList();
        } catch (Exception exception) {
            LOGGER.error("No se logró listar los usuarios con rol {}", rol, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de profesionales");
        }
    }

    /**
     * Usuarios de la empresa indicada cuyo rol está entre los elegibles, para
     * elegir el "profesional" que ejecuta una producción. A diferencia de
     * {@link #listarUsuariosPorRol(String)} sí queda acotado a una sola
     * empresa: parte del filtro por atributo "idempresa" (como
     * listarEmpleadosPorEmpresa) y luego resuelve el rol de cada uno para
     * quedarse solo con los elegibles.
     */
    public List<ProfesionalDomain> listarProfesionalesPorEmpresa(UUID idempresa, Set<String> rolesElegibles) {
        String token = obtenerTokenDeServicio();
        try {
            List<Map<String, Object>> usuarios = buscarUsuariosPorAtributo(token, "idempresa", idempresa);
            return usuarios.stream()
                    .filter(usuario -> rolesElegibles.contains(obtenerRolPrincipal(token, (String) usuario.get("id"))))
                    .map(this::mapearProfesional)
                    .toList();
        } catch (Exception exception) {
            LOGGER.error("No se logró listar los profesionales de la empresa {}", idempresa, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró consultar la lista de profesionales");
        }
    }

    private ProfesionalDomain mapearProfesional(Map<String, Object> usuario) {
        UUID id = UUID.fromString((String) usuario.get("id"));
        String correo = (String) usuario.get("email");
        String nombreCompleto = (String.valueOf(usuario.getOrDefault("firstName", "")) + " "
                + String.valueOf(usuario.getOrDefault("lastName", ""))).trim();
        return new ProfesionalDomain(id, nombreCompleto.isBlank() ? correo : nombreCompleto, correo);
    }

    @SuppressWarnings("unchecked")
    private UsuarioFincaResumenDomain mapearUsuarioResumen(Map<String, Object> usuario) {
        String correo = (String) usuario.get("email");
        String nombreCompleto = (String.valueOf(usuario.getOrDefault("firstName", "")) + " "
                + String.valueOf(usuario.getOrDefault("lastName", ""))).trim();
        Map<String, Object> atributos = (Map<String, Object>) usuario.getOrDefault("attributes", Map.of());
        String cedula = primerValorAtributo(atributos.get("cedula"));
        String telefono = primerValorAtributo(atributos.get("telefono"));
        boolean activo = Boolean.TRUE.equals(usuario.get("enabled"));

        return new UsuarioFincaResumenDomain(correo, nombreCompleto, cedula, telefono, activo);
    }

    /** Roles con los que puede aparecer un empleado en el listado — filtra
     * "default-roles-inventario" (asignado automáticamente por Keycloak a
     * todo usuario nuevo, ver [[keycloak-default-role-composite]]) y
     * CLIENTE/SUPERADMIN, que no son cuentas de empleado de esta empresa. */
    private static final Set<String> ROLES_EMPLEADO_VISIBLES = Set.of("ADMIN", "USUARIO", "PRODUCCION", "CALIDAD");

    private EmpleadoResumenDomain mapearEmpleadoResumen(String token, Map<String, Object> usuario) {
        String correo = (String) usuario.get("email");
        String nombreCompleto = (String.valueOf(usuario.getOrDefault("firstName", "")) + " "
                + String.valueOf(usuario.getOrDefault("lastName", ""))).trim();
        boolean activo = Boolean.TRUE.equals(usuario.get("enabled"));
        String rol = obtenerRolPrincipal(token, (String) usuario.get("id"));

        return new EmpleadoResumenDomain(correo, nombreCompleto.isBlank() ? correo : nombreCompleto, rol, activo);
    }

    /**
     * La búsqueda por atributo (buscarUsuariosPorAtributo) no devuelve los
     * roles del usuario, así que hay que pedirlos aparte. Cada usuario trae
     * SIEMPRE "default-roles-{realm}" además del rol que le asignamos
     * nosotros, por eso se filtra contra ROLES_EMPLEADO_VISIBLES.
     */
    private String obtenerRolPrincipal(String token, String idUsuario) {
        List<Map<String, Object>> roles = restClient.get()
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, idUsuario)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                });
        if (roles == null) {
            return null;
        }
        return roles.stream()
                .map(rol -> (String) rol.get("name"))
                .filter(ROLES_EMPLEADO_VISIBLES::contains)
                .findFirst()
                .orElse(null);
    }

    private String primerValorAtributo(Object valorAtributo) {
        if (valorAtributo instanceof List<?> lista && !lista.isEmpty()) {
            return String.valueOf(lista.get(0));
        }
        return null;
    }

    private String obtenerTokenDeServicio() {
        try {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);

            Map<String, Object> respuesta = restClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Object accessToken = respuesta == null ? null : respuesta.get("access_token");
            if (accessToken == null) {
                throw ServiceCustomException.createTechnicalException(
                        "Keycloak no devolvió access_token para el client de servicio " + clientId
                );
            }
            return accessToken.toString();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("No se logró autenticar el client de servicio ante Keycloak", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró conectar con Keycloak para crear el usuario");
        }
    }

    private String crearUsuarioKeycloak(String token, UsuarioFincaDomain datos) {
        String[] partesNombre = datos.getNombreCompleto().trim().split("\\s+", 2);
        String primerNombre = partesNombre[0];
        String apellidos = partesNombre.length > 1 ? partesNombre[1] : "";

        Map<String, Object> cuerpo = Map.of(
                "username", datos.getCorreo(),
                "email", datos.getCorreo(),
                "firstName", primerNombre,
                "lastName", apellidos,
                "enabled", true,
                "emailVerified", true,
                "requiredActions", List.of(),
                "attributes", Map.of(
                        "idcliente", List.of(datos.getIdcliente().toString()),
                        "cedula", List.of(datos.getCedula()),
                        "telefono", List.of(datos.getTelefono())
                ),
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", datos.getContrasena(),
                        "temporary", false
                ))
        );

        try {
            var respuesta = restClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();

            URI location = respuesta.getHeaders().getLocation();
            if (location == null) {
                throw ServiceCustomException.createTechnicalException(
                        "Keycloak no devolvió la ubicación del usuario recién creado"
                );
            }
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (HttpClientErrorException.Conflict exception) {
            throw ServiceCustomException.createBusinessException(
                    "Keycloak rechazó la creación por conflicto de correo: " + datos.getCorreo(),
                    "Ya existe un usuario registrado con ese correo"
            );
        } catch (Exception exception) {
            LOGGER.error("No se logró crear el usuario de finca en Keycloak", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró crear el usuario en Keycloak. Por favor intente nuevamente");
        }
    }

    private void asignarRol(String token, String rol, String idUsuario) {
        try {
            Map<String, Object> rolRepresentation = restClient.get()
                    .uri("/admin/realms/{realm}/roles/{rol}", realm, rol)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            restClient.post()
                    .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, idUsuario)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(List.of(rolRepresentation))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            LOGGER.error("El usuario {} se creó en Keycloak pero no se le pudo asignar el rol {}", idUsuario, rol, exception);
            throw ServiceCustomException.createTechnicalException(
                    exception,
                    "El usuario se creó pero no se le pudo asignar el rol " + rol + ". Contacte al administrador"
            );
        }
    }

    private String crearUsuarioAdminEmpresaKeycloak(String token, UUID idempresa, RegistroEmpresaDomain datos) {
        String[] partesNombre = datos.getNombreCompletoAdmin().trim().split("\\s+", 2);
        String primerNombre = partesNombre[0];
        String apellidos = partesNombre.length > 1 ? partesNombre[1] : "";

        Map<String, Object> cuerpo = Map.of(
                "username", datos.getCorreoAdmin(),
                "email", datos.getCorreoAdmin(),
                "firstName", primerNombre,
                "lastName", apellidos,
                "enabled", true,
                "emailVerified", true,
                "requiredActions", List.of(),
                "attributes", Map.of(
                        "idempresa", List.of(idempresa.toString())
                ),
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", datos.getContrasenaAdmin(),
                        "temporary", false
                ))
        );

        try {
            var respuesta = restClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();

            URI location = respuesta.getHeaders().getLocation();
            if (location == null) {
                throw ServiceCustomException.createTechnicalException(
                        "Keycloak no devolvió la ubicación del usuario recién creado"
                );
            }
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (HttpClientErrorException.Conflict exception) {
            throw ServiceCustomException.createBusinessException(
                    "Keycloak rechazó la creación por conflicto de correo: " + datos.getCorreoAdmin(),
                    "Ya existe un usuario registrado con ese correo"
            );
        } catch (Exception exception) {
            LOGGER.error("No se logró crear el usuario admin de la empresa en Keycloak", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró crear el usuario en Keycloak. Por favor intente nuevamente");
        }
    }

    private String crearUsuarioEmpleadoKeycloak(String token, UUID idempresa, EmpleadoDomain datos) {
        String[] partesNombre = datos.getNombreCompleto().trim().split("\\s+", 2);
        String primerNombre = partesNombre[0];
        String apellidos = partesNombre.length > 1 ? partesNombre[1] : "";

        Map<String, Object> cuerpo = Map.of(
                "username", datos.getCorreo(),
                "email", datos.getCorreo(),
                "firstName", primerNombre,
                "lastName", apellidos,
                "enabled", true,
                "emailVerified", true,
                "requiredActions", List.of(),
                "attributes", Map.of(
                        "idempresa", List.of(idempresa.toString())
                ),
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", datos.getContrasena(),
                        "temporary", false
                ))
        );

        try {
            var respuesta = restClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();

            URI location = respuesta.getHeaders().getLocation();
            if (location == null) {
                throw ServiceCustomException.createTechnicalException(
                        "Keycloak no devolvió la ubicación del usuario recién creado"
                );
            }
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (HttpClientErrorException.Conflict exception) {
            throw ServiceCustomException.createBusinessException(
                    "Keycloak rechazó la creación por conflicto de correo: " + datos.getCorreo(),
                    "Ya existe un usuario registrado con ese correo"
            );
        } catch (Exception exception) {
            LOGGER.error("No se logró crear el empleado en Keycloak", exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró crear el empleado en Keycloak. Por favor intente nuevamente");
        }
    }
}
