package com.example.chat_group.config;

import com.example.chat_group.controller.ChatController;
import com.example.chat_group.dto.ChatMessage;
import com.example.chat_group.service.PresenceService;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.java_websocket.server.WebSocketServer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@EnableWebSocketMessageBroker
public class Config implements WebSocketMessageBrokerConfigurer {


	@Override
	public void configureMessageBroker(MessageBrokerRegistry config) {
		config.enableSimpleBroker("/topic", "/queue")
				.setHeartbeatValue(new long[]{10000, 10000})   // 10s/10s
				.setTaskScheduler(heartBeatScheduler());
		config.setApplicationDestinationPrefixes("/app");
		config.setUserDestinationPrefix("/user");
	}

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		// Endpoint de handshake WebSocket. Ative SockJS para fallback.
		registry.addEndpoint("/ws")
				.setAllowedOriginPatterns("*"); // ajuste as origens em produção
		registry.addEndpoint("/ws")
				.setAllowedOriginPatterns("*")
				.withSockJS();
	}

	@Bean
	public TaskScheduler heartBeatScheduler() {
		ThreadPoolTaskScheduler t = new ThreadPoolTaskScheduler();
		t.setPoolSize(1);
		t.setThreadNamePrefix("ws-heartbeat-");
		t.initialize();
		return t;
	}

}
