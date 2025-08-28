package com.example.chat_group.config;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;

//@Configuration
public class Config extends WebSocketServer {

	private ConcurrentHashMap<WebSocket, String> userSessions = new ConcurrentHashMap<>();

	public Config(){
		super(new InetSocketAddress(8081));
	}

	@Override
	public void onOpen(WebSocket webSocket, ClientHandshake clientHandshake) {
		userSessions.put(webSocket, "");
		System.out.println("New connection: " + webSocket.getRemoteSocketAddress().getAddress().getHostName());
	}

	@Override
	public void onClose(WebSocket webSocket, int i, String s, boolean b) {
		userSessions.remove(webSocket);
		System.out.println("Connection closed: " + webSocket.getRemoteSocketAddress().getAddress().getHostName());
	}

	@Override
	public void onMessage(WebSocket webSocket, String message) {
		System.out.println("Message from " + webSocket.getRemoteSocketAddress().getAddress().getHostName() + ": " + message);
		for (WebSocket session : userSessions.keySet()) {
			if (session != webSocket) {
				session.send(message);
			}
		}
	}

	@Override
	public void onError(WebSocket webSocket, Exception e) {
		System.err.println("Error from " + (webSocket != null ? webSocket.getRemoteSocketAddress().getAddress().getHostName() : "unknown") + ": " + e.getMessage());
	}

	@Override
	public void onStart() {
		System.out.println("WebSocket server started on port: " + getPort());
	}
}
