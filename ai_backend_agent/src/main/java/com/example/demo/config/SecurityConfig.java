package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. Desactivamos CSRF. Es una protección para formularios web tradicionales, 
            // pero suele bloquear los handshakes de WebSockets y APIs REST.
            .csrf(csrf -> csrf.disable())
            
            // 2. Configuramos las reglas de autorización de rutas
            .authorizeHttpRequests(auth -> auth
                // Permitimos el acceso público ÚNICAMENTE a la ruta del socket.
                // Recuerda: la seguridad real la está aplicando nuestro JwtHandShakeInterceptor.
                .requestMatchers("/ai-agent/**").permitAll() 
                
                // Cualquier otra ruta en el futuro requerirá autenticación
                .anyRequest().authenticated()
            );

        return http.build();
    }
}