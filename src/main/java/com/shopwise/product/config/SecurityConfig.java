
package com.shopwise.product.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        return http

                // REST APIs use JWT, not browser sessions.
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public health endpoint
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**"
                        ).permitAll()

                  // Product read access

                .requestMatchers(HttpMethod.GET, "/api/products/*/audit")
                 .hasRole("ADMIN")

                 .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**")
                 .hasAnyRole("CUSTOMER", "ADMIN", "INVENTORY_MANAGER")

                  // Product creation
                 .requestMatchers( HttpMethod.POST, "/api/products", "/api/products/**")
                        .hasRole("ADMIN")

                 // Product update
                 .requestMatchers( HttpMethod.PUT,"/api/products", "/api/products/**"
                        ).hasRole("ADMIN")

                  // Product deletion
                 .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/products",
                                "/api/products/**"
                        )
                        .hasRole("ADMIN")

                        // Reject unsupported Product API methods
                        .requestMatchers("/api/products/**")
                        .denyAll()

                        // Any other API requires authentication
                        .requestMatchers("/api/**")
                        .authenticated()

                        // Deny all other unmatched endpoints
                        .anyRequest()
                        .denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                )

                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            Collection<GrantedAuthority> authorities =
                    new ArrayList<>();

            Object realmAccessClaim =
                    jwt.getClaim("realm_access");

            if (realmAccessClaim instanceof Map<?, ?> realmAccess) {

                Object rolesClaim = realmAccess.get("roles");

                if (rolesClaim instanceof Collection<?> roles) {

                    roles.stream()
                            .filter(String.class::isInstance)
                            .map(String.class::cast)
                            .map(role -> new SimpleGrantedAuthority(
                                    "ROLE_" + role
                            ))
                            .forEach(authorities::add);
                }
            }

            return authorities;
        });

        return converter;
    }
}
