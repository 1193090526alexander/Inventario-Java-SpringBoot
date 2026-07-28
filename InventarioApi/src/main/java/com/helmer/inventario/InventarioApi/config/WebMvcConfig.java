package com.helmer.inventario.InventarioApi.config;

import com.helmer.inventario.InventarioApi.security.ModuloAccesoInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final ModuloAccesoInterceptor moduloAccesoInterceptor;

    public WebMvcConfig(ModuloAccesoInterceptor moduloAccesoInterceptor) {
        this.moduloAccesoInterceptor = moduloAccesoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(moduloAccesoInterceptor).addPathPatterns("/Api/v1/**");
    }
}
