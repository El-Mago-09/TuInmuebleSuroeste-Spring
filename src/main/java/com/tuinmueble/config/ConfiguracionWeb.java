package com.tuinmueble.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de Spring MVC: registra el interceptor de sesión en las rutas privadas.
 */
@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new SesionInterceptor())
                .addPathPatterns("/mi-cuenta/**", "/publicar/**", "/favoritos/**",
                                 "/inmuebles/*/solicitar", "/admin/**");
        registro.addInterceptor(new ApiSesionInterceptor())
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**");
    }
}
