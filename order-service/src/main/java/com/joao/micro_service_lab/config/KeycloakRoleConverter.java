
package com.joao.micro_service_lab.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.*;

/**
 * Custom JWT converter for extracting roles from Keycloak tokens.
 * 
 * This converter processes JWT tokens from Keycloak and extracts roles
 * from the 'resource_access' claim. The roles are processed with smart logic:
 * - Technical roles (containing '_') stay as-is (e.g., ORDER_READ)
 * - User roles (without '_') get ROLE_ prefix (e.g., ROLE_ADMIN)
 * 
 * Keycloak token structure for service-to-service communication:
 * {
 *   "resource_access": {
 *     "order-service": {
 *       "roles": ["ORDER_READ", "ORDER_WRITE", "admin", ...]
 *     }
 *   }
 * }
 */
@Slf4j
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    /**
     * The client ID configured in Keycloak for this service.
     * This must match the client ID used in the Keycloak realm configuration.
     * Used to extract roles specific to the order-service client.
     */
    private static final String ORDER_SERVICE_CLIENT = "order-service";

    /**
     * Converts a JWT token into a collection of Spring Security authorities.
     * 
     * This method implements smart role processing:
     * 1. Extracts resource_access claim from JWT token
     * 2. Looks for roles assigned to the order-service client
     * 3. Processes each role based on its type (technical vs user)
     * 4. Returns appropriate GrantedAuthority objects
     * 
     * @param jwt The JWT token to convert
     * @return Collection of GrantedAuthority objects representing user roles
     */
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Initialize list to hold processed authorities
        List<GrantedAuthority> authorities = new ArrayList<>();

        // Extract the resource_access claim from the JWT token
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        
        // Proceed only if resource_access claim exists
        if (resourceAccess != null) {
            // Get the specific client's access information using the ORDER_SERVICE_CLIENT
            Map<String, Object> client = (Map<String, Object>) resourceAccess.get(ORDER_SERVICE_CLIENT);

            // Proceed only if the client is found in resource_access
            if (client != null) {
                // Extract the roles list from the client configuration
                List<String> roles = (List<String>) client.get("roles");

                // Process roles if they exist
                if (roles != null) {
                    roles.forEach(role -> {
                        // Smart role processing logic:
                        // Rule: Permission roles (technical) stay WITHOUT ROLE_ prefix
                        if (role.contains("_")) {
                            // Technical roles like ORDER_READ, ORDER_WRITE stay as-is
                            authorities.add(new SimpleGrantedAuthority(role));
                            log.debug("Technical authority added: {}", role);
                        } else {
                            // User roles like admin, user get ROLE_ prefix
                            String authority = "ROLE_" + role.toUpperCase();
                            authorities.add(new SimpleGrantedAuthority(authority));
                            log.debug("User role converted and added: {}", authority);
                        }
                    });
                }
            }
        }

        // Log final authorities for debugging purposes
        log.debug("Final authorities processed: {}", authorities);
        return authorities;
    }
}

