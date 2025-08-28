package com.example.chat_group.controller;

import com.example.chat_group.service.PresenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class WsChatController {

	private PresenceService presenceService;
	private  PresenceBroadcaster broadcaster;


	@Autowired
	public WsChatController(PresenceService presenceService, PresenceBroadcaster broadcaster) {
		this.presenceService = presenceService;
		this.broadcaster = broadcaster;
	}

	@MessageMapping("chat.sendMessage")
	@SendTo("/topic/public")
	public WsChatMessage sendMessage(@Payload WsChatMessage message){

		System.out.println("Message Received : " + message.getContent());

		return message;
	}


	@MessageMapping("chat.addUser")
	@SendTo("/topic/chat")
	public WsChatMessage addUser(@Payload WsChatMessage message, SimpMessageHeaderAccessor headerAccessor){
		var sessionId = headerAccessor.getSessionId();
		headerAccessor.getSessionAttributes().put("username", message.getSender());
		presenceService.add(sessionId, message.getSender());

		// avisa a todos a nova contagem
		broadcaster.broadcastUsers();

		message.setType(WsChatMessageType.JOIN);
		return message;
	}

	@MessageMapping("users.request")
	@SendTo("/topic/users")
	public Map<String, Object> requestUsers() {
		var users = presenceService.listUsers();
		return Map.of("count", users.size(), "users", users);
	}

}
