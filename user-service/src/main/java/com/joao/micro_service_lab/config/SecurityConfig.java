
package com.joao.micro_service_lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the User Service.
 * Configures JWT-based authentication with Keycloak integration.
 */
@Configuration
@EnableMethodSecurity // Enables method-level security with @PreAuthorize, @PostAuthorize, etc.
public class SecurityConfig {

    /**
     * Configures the main security filter chain for HTTP requests.
     * 
     * @param http HttpSecurity builder to configure
     * @return SecurityFilterChain with configured security rules
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF protection as we're using stateless JWT authentication
                .csrf(AbstractHttpConfigurer::disable)
                
                // Configure authorization rules for HTTP requests
                .authorizeHttpRequests(auth -> auth
                        // All requests must be authenticated (require valid JWT token)
                        .anyRequest().authenticated()
                )
                
                // Configure OAuth2 resource server to validate JWT tokens
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt
                                // Use custom JWT converter to extract roles from Keycloak token
                                .jwtAuthenticationConverter(jwtAuthConverter())
                        )
                );
        return http.build();
    }

    /**
     * Creates a custom JWT authentication converter.
     * This converter extracts authorities/roles from the JWT token using our KeycloakRoleConverter.
     * 
     * @return JwtAuthenticationConverter configured with KeycloakRoleConverter
     */
    @Bean
    JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        // Set custom converter to extract roles from Keycloak's resource_access claim
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return converter;
    }

}

