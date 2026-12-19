package com.proyecto.Backend.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.proyecto.Backend.security.Jwt.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${CORS_ALLOWED_ORIGIN_PATTERNS:http://localhost:[*],http://127.0.0.1:[*],https://localhost,https://localhost:[*],capacitor://localhost,http://10.110.16.29:[*]}")
    private String allowedOrigins;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. Permitir todas las peticiones OPTIONS (Preflight del navegador)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // El cambio de contraseña de otros usuarios requiere autoridad de administrador.
                        .requestMatchers("/auth/admin/change-password").hasAuthority("ROLE_ADMIN")
                        // El usuario puede cambiar su propia contraseña con una sesión autenticada.
                        .requestMatchers("/auth/change-password/**").authenticated()
                        // Las operaciones de catalogo y administracion se reservan al administrador.
                        .requestMatchers(HttpMethod.POST, "/textos", "/textos/**", "/ejemplares", "/ejemplares/**",
                                "/roles", "/roles/", "/roles/**", "/menu", "/menu/", "/menu/**", "/digitales/**")
                                .hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/textos", "/textos/**", "/ejemplares", "/ejemplares/**",
                                "/roles", "/roles/**", "/menu", "/menu/**")
                                .hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/textos", "/textos/**", "/ejemplares", "/ejemplares/**",
                                "/roles", "/roles/**", "/menu", "/menu/**")
                                .hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/textos", "/textos/**", "/ejemplares", "/ejemplares/**",
                                "/roles", "/roles/**", "/menu", "/menu/**")
                                .hasAuthority("ROLE_ADMIN")
                        // Invitados pueden buscar el catálogo y consultar los valores de sus filtros.
                        .requestMatchers(HttpMethod.GET,
                                "/textos/buscar",
                                "/digitales/buscar",
                                "/api/areas",
                                "/autores/autores",
                                "/editorial/editoriales",
                                "/tipos/tipos")
                                .permitAll()
                        // Las imágenes se muestran en el frontend como recursos públicos; las cargas siguen protegidas.
                        .requestMatchers(HttpMethod.GET, "/media/**").permitAll()
                        // 3. Rutas públicas
                        .requestMatchers("/auth/**", "/error").permitAll()
                        // 4. Rutas aseguradas con token
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        configuration.setAllowedOriginPatterns(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "Origin"
        ));
        
        configuration.setExposedHeaders(List.of("Authorization"));
        
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
