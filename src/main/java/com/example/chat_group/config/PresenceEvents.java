package com.example.chat_group.config;

import com.example.chat_group.service.PresenceService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class PresenceEvents {

	private final PresenceService presence;

	public PresenceEvents(PresenceService presence) { this.presence = presence; }

	@EventListener
	public void onDisconnect(SessionDisconnectEvent e) {
		String sessionId = e.getSessionId();
		presence.remove(sessionId);
	}
}
