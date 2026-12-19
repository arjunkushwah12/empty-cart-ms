package com.emptycart.user_service.config;


import com.emptycart.platform.security.JsonSecurityErrorHandler;
import com.emptycart.platform.security.SecurityDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter converter, JsonSecurityErrorHandler errors) throws Exception {
        SecurityDefaults.apply(http, converter, errors);
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**","/error").permitAll()
                        .requestMatchers("/api/v1/users/me", "/api/v1/users/me/**").authenticated()
                        .requestMatchers("/api/v1/users","/api/v1/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/vendors/*/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/vendors").hasRole("ADMIN")
                        .anyRequest().authenticated());
        return http.build();
    }
        //                        .requestMatchers("/api/v1/users/me").authenticated()
}
