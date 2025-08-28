package com.example.chat_group.controller;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WsChatMessage {

	private String sender;
	private String content;
	private WsChatMessageType type;


}
