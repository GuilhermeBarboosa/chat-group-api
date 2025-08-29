package com.example.chat_group.service;

import com.example.chat_group.dto.ChatMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PresenceService {
	private final ConcurrentHashMap<String, String> sessions = new ConcurrentHashMap<>();

	public void add(String sessionId, String username) {
		sessions.put(sessionId, username);
	}

	public void remove(String sessionId) {
		sessions.remove(sessionId);
	}

	public int size() {
		return sessions.size();
	}

	public List<String> getAllUsers() {
		return sessions.values().stream().distinct().toList();
	}

	public String getUsername(String sessionId) {
		return sessions.get(sessionId);
	}


}