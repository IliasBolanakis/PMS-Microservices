package com.iliasbolan.taskservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Global Cross-Origin Resource Sharing (CORS) configuration for the application.
 * <p>
 * This configuration class ensures that the frontend application (running on a different port/domain)
 * is permitted to make HTTP requests to this backend service. Without this, the browser would block
 * requests due to security policies.
 * </p>
 */
@Configuration
public class CorsConfig {

    /**
     * Defines the CORS configuration bean.
     * <p>
     * Specifically allows requests from the React frontend (running at http://localhost:3000 or external ip)
     * to access all endpoints ("/**") of this service. It permits standard HTTP methods
     * (GET, POST, PUT, DELETE, OPTIONS) and allows all headers (needed for JWT authorization).
     * </p>
     *
     * @return A WebMvcConfigurer instance containing the CORS mapping rules.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins(
                                "http://localhost:3000",      // Allows locally
                                "http://34.140.231.32:3000"   // Allows the Cloud Site
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}