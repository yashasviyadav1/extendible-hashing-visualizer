package com.hashing.extendible.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * This stops other websites from calling the server API from a visitor's browser.
 * It's a BROWSER LEVEL CHECK
 * Server tells browser to reject this req as its from un configured origin, and browser rejects it finally
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    // fetch the list of allowed origins (urls) from the env variable of the backend hosted machine,
    public CorsConfig(@Value("${app.allowed-origins}") String[] allowedOrigins){
        this.allowedOrigins = allowedOrigins;
    }

    //  browser checks weather the incoming request has these parameters or not, if not it sends 403
    @Override
    public void addCorsMappings(CorsRegistry registry){
        registry.addMapping("/api/**")
                .allowedOrigins(this.allowedOrigins)
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Content-Type");
    }
}
