package com.example.demo.config;

import com.example.demo.websocket.AgentSocketHandler;
import com.example.demo.security.JwtHandShakeInterceptor; // <-- Apunta a la carpeta 'security' y usa la 'S' mayúscula
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AgentSocketHandler agentSocketHandler;
    private final JwtHandShakeInterceptor jwtHandShakeInterceptor; // <-- Respetamos la 'S' mayúscula

    public WebSocketConfig(AgentSocketHandler agentSocketHandler, 
                           JwtHandShakeInterceptor jwtHandShakeInterceptor) {
        this.agentSocketHandler = agentSocketHandler;
        this.jwtHandShakeInterceptor = jwtHandShakeInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(agentSocketHandler, "/ai-agent")
                .setAllowedOrigins("*") 
                .addInterceptors(jwtHandShakeInterceptor); 
    }
}