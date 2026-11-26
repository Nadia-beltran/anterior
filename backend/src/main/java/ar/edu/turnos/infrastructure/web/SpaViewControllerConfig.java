package ar.edu.turnos.infrastructure.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class SpaViewControllerConfig implements WebMvcConfigurer {

    private static final List<String> SPA_ROUTES = List.of("/login", "/agenda", "/admin", "/audit");

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        SPA_ROUTES.forEach(route -> registry.addViewController(route).setViewName("forward:/index.html"));
    }
}
