package com.chascone.cafe.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomUserDetailsService userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler()))
                .authorizeHttpRequests(auth -> auth
                        // Documentacion y consola de base de datos
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                                "/h2-console/**", "/error")
                        .permitAll()

                        // Endpoints publicos (version v1 y alias legado /api)
                        .requestMatchers("/api/auth/login", "/api/v1/auth/login",
                                "/api/auth/register", "/api/v1/auth/register")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/v1/productos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/pedidos", "/api/v1/pedidos").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/mensajes", "/api/v1/mensajes").permitAll()

                        // Sesion del usuario autenticado (incluye renovacion de token)
                        .requestMatchers(HttpMethod.GET, "/api/auth/me", "/api/v1/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/auth/refresh", "/api/v1/auth/refresh")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/pedidos/mis-pedidos", "/api/v1/pedidos/mis-pedidos")
                        .authenticated()

                        // Solo administradores
                        .requestMatchers("/api/usuarios/**", "/api/v1/usuarios/**",
                                "/api/reportes/**", "/api/v1/reportes/**")
                        .hasRole("ADMIN")

                        // Productos: el vendedor puede crear/editar, solo el admin elimina
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**", "/api/v1/productos/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/productos/**", "/api/v1/productos/**")
                        .hasAnyRole("ADMIN", "VENDEDOR")

                        // Operacion diaria: administradores y vendedores
                        .requestMatchers("/api/pedidos/**", "/api/v1/pedidos/**",
                                "/api/mensajes/**", "/api/v1/mensajes/**",
                                "/api/alertas/**", "/api/v1/alertas/**")
                        .hasAnyRole("ADMIN", "VENDEDOR")

                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"estado\":401,\"mensaje\":\"Debes iniciar sesion para acceder a este recurso.\"}");
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, deniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"estado\":403,\"mensaje\":\"No tienes permisos para realizar esta accion.\"}");
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:4173",
                "http://127.0.0.1:4173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
