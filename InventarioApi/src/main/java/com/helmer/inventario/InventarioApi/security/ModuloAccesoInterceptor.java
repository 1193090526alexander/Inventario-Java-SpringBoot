package com.helmer.inventario.InventarioApi.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.helmer.inventario.EmpresaModuloRepository;
import com.helmer.inventario.InventarioApi.response.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.UUID;

/**
 * Bloquea, a nivel de API (no solo escondiendo el menú del frontend), los
 * endpoints de un módulo que el SUPERADMIN no habilitó para la empresa del
 * llamador. Ver {@link RequiereModulo}. Un endpoint sin esa anotación no se
 * toca acá — sigue protegido solo por rol (SecurityConfig), como siempre.
 */
@Component
public class ModuloAccesoInterceptor implements HandlerInterceptor {

    private final ContextoUsuarioActual contextoUsuarioActual;
    private final EmpresaModuloRepository empresaModuloRepository;
    private final ObjectMapper objectMapper;

    public ModuloAccesoInterceptor(
            ContextoUsuarioActual contextoUsuarioActual,
            EmpresaModuloRepository empresaModuloRepository,
            ObjectMapper objectMapper) {
        this.contextoUsuarioActual = contextoUsuarioActual;
        this.empresaModuloRepository = empresaModuloRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequiereModulo requiereModulo = handlerMethod.getMethodAnnotation(RequiereModulo.class);
        if (requiereModulo == null) {
            return true;
        }

        // null = SUPERADMIN o cuenta ADMIN/USUARIO de antes de esta
        // funcionalidad (sin claim "idempresa") — ninguna de las dos queda
        // restringida por módulos, igual que se decidió para el resto de
        // esta fase.
        UUID idempresa = contextoUsuarioActual.idempresaDelToken();
        if (idempresa == null) {
            return true;
        }

        List<String> modulosPermitidos = List.of(requiereModulo.value());
        if (empresaModuloRepository.existsByEmpresaIdempresaAndModuloIn(idempresa, modulosPermitidos)) {
            return true;
        }

        responderSinAcceso(response);
        return false;
    }

    private void responderSinAcceso(HttpServletResponse response) throws Exception {
        Response<Object> cuerpo = new Response<>();
        cuerpo.addErrorMessage("Tu empresa no tiene habilitado este módulo");

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(cuerpo));
    }
}
