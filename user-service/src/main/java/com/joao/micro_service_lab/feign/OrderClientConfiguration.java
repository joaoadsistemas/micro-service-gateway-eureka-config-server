package com.joao.micro_service_lab.feign;

import feign.RequestInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

/**
 * Configuration for OAuth2 Client Credentials authentication with Feign clients.
 * 
 * This configuration enables automatic token acquisition and injection for service-to-service
 * communication using the OAuth2 Client Credentials flow with Keycloak.
 * 
 * 🔄 **Behind the Scenes Flow:**
 * 1. Spring Security detects OAuth2 client registration in configuration
 * 2. OAuth2AuthorizedClientManager is auto-configured with client credentials
 * 3. When Feign makes a request, this interceptor triggers
 * 4. Spring POSTs to Keycloak token endpoint with client credentials
 * 5. Keycloak validates client and returns JWT access token
 * 6. Token is cached and injected into Feign request headers
 * 7. Order service receives and validates the JWT token
 * 
 * 🎯 **Keycloak Communication (Automatic):**
 * POST http://localhost:8180/realms/keyclock-test/protocol/openid-connect/token
 * Headers: Content-Type: application/x-www-form-urlencoded
 * Body: 
 *   grant_type=client_credentials&
 *   client_id=user-service&
 *   client_secret=FbHdlE5ztx4hVJmRLU5qgX0xtixnrAtN&
 *   scope=openid
 * 
 * 🔐 **Security Benefits:**
 * - No human interaction required (machine-to-machine)
 * - Tokens are automatically cached and refreshed
 * - Each service authenticates as itself, not as users
 * - Zero-trust architecture maintained
 */
@Configuration
@RequiredArgsConstructor
public class OrderClientConfiguration {

    /**
     * Spring Security's OAuth2 client manager that handles token acquisition,
     * caching, and refresh automatically. This bean is auto-configured when
     * spring-security-oauth2-client is on the classpath and OAuth2 client
     * registration is configured.
     */
    private final OAuth2AuthorizedClientManager clientManager;

    /**
     * Creates a Feign RequestInterceptor that automatically adds OAuth2 tokens
     * to all outgoing requests to the order service.
     * 
     * 🤖 **Automatic Token Management:**
     * - Checks if valid token exists in cache
     * - If not, makes POST request to Keycloak token endpoint
     * - Extracts JWT access token from response
     * - Caches token for future requests
     * - Automatically refreshes when token expires
     * 
     * @return RequestInterceptor that adds Authorization header with Bearer token
     */
    @Bean
    public RequestInterceptor oauth2FeignInterceptor() {
        return request -> {
            // Step 1: Build authorization request for client credentials flow
            // Spring will use the "order-service" client registration from user-service.yml
            OAuth2AuthorizeRequest authorizeRequest =
                    OAuth2AuthorizeRequest.withClientRegistrationId("order-service")
                            .principal("user-service")  // The service acting as the principal
                            .build();

            // Step 2: Spring Security does the magic behind the scenes:
            // - Checks token cache for existing valid token
            // - If no valid token, makes HTTP POST to Keycloak
            // - Uses client credentials from configuration (client-id, client-secret)
            // - Parses JWT response and extracts access token
            // - Caches token for subsequent requests
            OAuth2AuthorizedClient client =
                    clientManager.authorize(authorizeRequest);

            // Step 3: Extract the JWT token value from the authorized client
            // This token contains the service's permissions (ORDER_READ, etc.)
            String token = client.getAccessToken().getTokenValue();
            
            // Step 4: Inject the token into the Feign request as Bearer token
            // Order service will validate this JWT and check permissions
            request.header("Authorization", "Bearer " + token);
        };
    }
}
