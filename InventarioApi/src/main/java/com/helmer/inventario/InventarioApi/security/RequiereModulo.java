package com.helmer.inventario.InventarioApi.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un endpoint como perteneciente a uno o más módulos (los mismos
 * nombres que NAV_GROUPS en el frontend y que empresa_modulo guarda en la
 * base de datos). {@link ModuloAccesoInterceptor} exige que la empresa del
 * llamador tenga habilitado AL MENOS UNO de los módulos listados; si el
 * método no lleva esta anotación, el endpoint queda accesible sin importar
 * los módulos habilitados (geografía, profesional, endpoints de empresa
 * que ya están protegidos por rol).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RequiereModulo {
    String[] value();
}
