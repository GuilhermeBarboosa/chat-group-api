package com.example.chat_group.config;

import com.example.chat_group.controller.WsChatMessage;
import com.example.chat_group.controller.WsChatMessageType;
import com.example.chat_group.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class WsEventListener {

//	private Logger log = org.slf4j.LoggerFactory.getLogger(WsEventListener.class);
	private final PresenceService presence;
	private final SimpMessageSendingOperations messageSendingOperations;

	@EventListener
	public void handleWsDisconnectListener(SessionDisconnectEvent event){
		String sessionId = (String) event.getMessage().getHeaders().get("simpSessionId");

		StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
		String username = (String) headerAccessor.getSessionAttributes().get("username");
		if(username != null){
			presence.remove(sessionId);

			System.out.println("User Disconnected : " + username);
			var message = WsChatMessage.builder()
					.type(WsChatMessageType.LEAVE)
					.sender(username)
					.build();

			messageSendingOperations.convertAndSend("/topic/public", message);
		}
	}

}
