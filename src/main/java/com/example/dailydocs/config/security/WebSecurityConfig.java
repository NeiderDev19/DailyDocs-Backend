package com.example.dailydocs.config.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.config.Customizer;

import com.example.dailydocs.handlers.CustomOAuth2SuccessHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    private final JwtAuthorizationFilter jwtAuthorizationFilter; // tu clase con doFilterInternal
    private final AuthenticationProvider authenticationProvider;

    @Autowired
    CustomOAuth2UserService customOAuth2UserService;
    
    @Autowired
    CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    public WebSecurityConfig(JwtAuthorizationFilter jwtAuthorizationFilter,
                          AuthenticationProvider authenticationProvider) {
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
        this.authenticationProvider = authenticationProvider;
    }


    @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(Customizer.withDefaults())// o tu config de CORS
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/authenticate/login","/api/authenticate/recodificarContraseñas",
            "api/usuarios/register",
            "api/authenticate/**").permitAll()
            .requestMatchers("/oauth2/**").permitAll() // importante: permitir endpoints de oauth2
            .requestMatchers("/docs/swagger-ui/**",  // Swagger UI
            "/v3/api-docs/**",      // Documentación API
            "/swagger-ui/**",       // Swagger UI (otra forma de acceder)
            "/swagger-resources/**",
            "/webjars/**").permitAll() 
            .requestMatchers("/ws/**").permitAll()
            .anyRequest().authenticated()
        )
        .headers(headers -> headers
            .frameOptions(frame -> frame.disable()) // 🔑 necesario para que cargue el iframe de H2
        )
        .oauth2Login(oauth -> oauth
            .loginPage("/oauth2/authorization/google")
            .successHandler(customOAuth2SuccessHandler) // 👈 usa tu handler para devolver el JWT
            .userInfoEndpoint(userInfo -> 
                userInfo.userService(customOAuth2UserService)
            )
        )
        // 🔹 Soporte para JWT en endpoints API
        //.oauth2ResourceServer(oauth2 -> oauth2.jwt())
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

    http.authenticationProvider(authenticationProvider);
    http.addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
}


@Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // tu frontend
        configuration.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("*")); // ✅ permitir todos los headers
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }


    
}
