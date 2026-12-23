package com.emptycart.gateway.config;

import com.emptycart.platform.security.JsonSecurityErrorHandler;
import com.emptycart.platform.security.SecurityDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationConverter converter, JsonSecurityErrorHandler errors) throws Exception {

        SecurityDefaults.apply(http, converter, errors);
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/v1/products/mine", "/api/v1/products/pending").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/categories", "/api/v1/categories/*",
                                "/api/v1/products", "/api/v1/products/*").permitAll()
                        .requestMatchers("/api/v1/auth/**", "/error").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}