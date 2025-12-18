package com.example.hit_networking_base.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/webjars/**",

            // Public APIs
            "/api/v1/auth/**",
            "/auth/set-front",

            // Allow root & error
            "/",
            "/error"
    };

    private static final String ADMIN = "/api/v1/admin/**";
    private static final String USER = "/api/v1/users/**";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors().and()
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // Swagger + public routes
                        .antMatchers(SWAGGER_WHITELIST).permitAll()

                        // OPTIONS requests (Swagger needs this)
                        .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Role required APIs
                        .antMatchers(ADMIN).hasAnyRole("ADMIN", "BQT")
                        .antMatchers(USER).hasAnyRole("USER", "ADMIN", "BQT", "TV")

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                );

        // Register JWT filter AFTER public URLs have been permitted
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowCredentials(true);

        // Allow Swagger & Render & Localhost
        cors.setAllowedOrigins(List.of(
                "http://localhost:8080",
                "http://localhost:5174",
                "http://127.0.0.1:5500",
                "http://localhost",
                "https://hit-network-system.onrender.com",
                "https://hitnetwork.onrender.com"
        ));

        cors.setAllowedHeaders(List.of(
                "Origin", "Content-Type", "Accept", "Authorization"
        ));
        cors.setExposedHeaders(List.of("Authorization"));

        cors.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);

        return new CorsFilter(source);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
