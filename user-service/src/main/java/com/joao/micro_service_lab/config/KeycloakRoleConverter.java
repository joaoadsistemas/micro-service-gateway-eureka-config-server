package com.joao.micro_service_lab.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Custom JWT converter for extracting roles from Keycloak tokens.
 * 
 * This converter processes JWT tokens from Keycloak and extracts user roles
 * from the 'resource_access' claim. The roles are then converted to Spring Security
 * GrantedAuthority objects with the 'ROLE_' prefix.
 * 
 * Keycloak token structure:
 * {
 *   "resource_access": {
 *     "client-id": {
 *       "roles": ["admin", "user", ...]
 *     }
 *   }
 * }
 */
@Slf4j
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    /**
     * The client ID configured in Keycloak.
     * This must match the client ID used in the Keycloak realm configuration.
     */
    private final String CLIENT_ID = "api-gateway";

    /**
     * Converts a JWT token into a collection of Spring Security authorities.
     * 
     * @param jwt The JWT token to convert
     * @return Collection of GrantedAuthority objects representing user roles
     */
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Extract the resource_access claim from the JWT token
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

        // If no resource_access claim is found, return empty authorities
        if (resourceAccess == null) return List.of();

        // Get the specific client's access information using the CLIENT_ID
        Map<String, Object> client = (Map<String, Object>) resourceAccess.get(CLIENT_ID);

        // If the client is not found in resource_access, return empty authorities
        if (client == null) return List.of();

        // Extract the roles list from the client configuration
        List<String> roles = (List<String>) client.get("roles");

        // Convert each role to a Spring Security GrantedAuthority with ROLE_ PREFIX
        // Example: "admin" -> "ROLE_ADMIN"
        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.getDefault())))
                .toList();
    }
}

