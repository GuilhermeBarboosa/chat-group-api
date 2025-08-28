package com.example.chat_group.controller;

import com.example.chat_group.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PresenceBroadcaster {
	private final SimpMessageSendingOperations messagingTemplate;
	private final PresenceService presenceService;

	public void broadcastUsers() {
		var users = presenceService.listUsers();
		var payload = Map.of(
				"count", users.size(),
				"users", users
		);
		messagingTemplate.convertAndSend("/topic/users", payload);
	}
}
