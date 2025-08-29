package com.example.chat_group.controller;

import com.example.chat_group.dto.ChatMessage;
import com.example.chat_group.service.PresenceService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.List;

@Controller
public class ChatController {

	private final SimpMessagingTemplate messenger;
	private final PresenceService presence;

	public ChatController(SimpMessagingTemplate messenger, PresenceService presence) {
		this.messenger = messenger;
		this.presence = presence;
	}

	@MessageMapping("/chat.addUser")
	@SendTo("/topic/public")
	public ChatMessage addUser(@Payload ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {

		System.out.println("Message: " + message.toString());

		// Adiciona o usuário na sessão
		headerAccessor.getSessionAttributes().put("username", message.getSender());
		String sessionId = headerAccessor.getSessionId();
		presence.add(sessionId, message.getSender());
		System.out.println("Session: " + headerAccessor.getSessionAttributes().toString());

		// Define tipo da mensagem
		message.setType("JOIN");
		message.setContent("User " + message.getSender() + " connected");

		System.out.println("User Connected: " + message.toString());

//		messenger.convertAndSend("/topic/users", presence.size());
//		messenger.convertAndSend("/topic/users/list", presence.getAllUsers());

		return message;
	}

	@MessageMapping("/chat.sendMessage")
	@SendTo("/topic/public")
	public ChatMessage sendMessage(@Payload ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {
		message.setType("CHAT");
		return message;
	}

	@MessageMapping("/chat.size")
	@SendTo("/topic/users")
	public int size() {
		return presence.size();
	}

	@MessageMapping("/chat.list.users")
	@SendTo("/topic/users/list")
	public List<String> usuariosLista() {
		System.out.println("Usuarios logados:" + presence.getAllUsers());
		return presence.getAllUsers();
	}

	// Cliente envia para /app/chat.public -> broadcast em /topic/public
	@MessageMapping("/chat.public")
	@SendTo("/topic/public")
	public ChatMessage broadcast(ChatMessage message) {
		return message;
	}

	// Cliente envia para /app/chat.room -> servidor publica em /topic/room.{nome}
	@MessageMapping("/chat.room")
	public void room(@Payload ChatMessage message) {
		String room = (message.getRoom() == null || message.getRoom().isBlank()) ? "general" : message.getRoom();
		messenger.convertAndSend("/topic/room." + room, message);
	}

	// Envio para um usuário específico: subscribe em /user/queue/replies
	@MessageMapping("/chat.dm")
	public void direct(@Payload ChatMessage message, @Header("simpSessionId") String sessionId) {
		// Aqui você precisaria mapear sessionId->username, ou receber o destino no payload.
		// Exemplo simples: responde para o próprio remetente (fila privada)
		messenger.convertAndSendToUser(sessionId, "/queue/replies", message);
	}


	@MessageMapping("/chat.leave")
	public void leave(SimpMessageHeaderAccessor accessor) {
		String sessionId = accessor.getSessionId();
		String username = presence.getUsername(sessionId);
		presence.remove(sessionId);

		ChatMessage msg = new ChatMessage();
		msg.setType("LEAVE");
		msg.setSender(username != null ? username : sessionId);
		msg.setContent((username != null ? username : "Alguém") + " saiu do chat");

		messenger.convertAndSend("/topic/public", msg);
		messenger.convertAndSend("/topic/users", presence.size());
		messenger.convertAndSend("/topic/users/list", presence.getAllUsers());
	}

}