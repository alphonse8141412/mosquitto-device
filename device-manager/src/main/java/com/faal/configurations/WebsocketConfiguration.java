package com.faal.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebsocketConfiguration implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");

    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/device-values").setAllowedOriginPatterns("*").withSockJS();
        registry.addEndpoint("/device-values").setAllowedOriginPatterns("*");

        registry.addEndpoint("/device-saved-values").setAllowedOriginPatterns("*").withSockJS();
        registry.addEndpoint("/device-saved-values").setAllowedOriginPatterns("*");
    }
}
