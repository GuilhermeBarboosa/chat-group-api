package com.example.chat_group.service;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PresenceService {
	private final ConcurrentHashMap<String, String> sessions = new ConcurrentHashMap<>();

	public void add(String sessionId, String username) {
		// Mensagens claras caso venha nulo:
		Objects.requireNonNull(sessionId, "sessionId não pode ser nulo");
		Objects.requireNonNull(username,  "username não pode ser nulo");
		sessions.put(sessionId, username);
	}

	public void remove(String sessionId) {
		if (sessionId != null) sessions.remove(sessionId);
	}

	public Collection<String> listUsers() {
		return new HashSet<>(sessions.values()); // dedup nomes repetidos (várias abas)
	}
}