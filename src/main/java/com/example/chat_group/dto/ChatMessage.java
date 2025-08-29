package com.example.chat_group.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Data
public class ChatMessage {
	private String sender;
	private String content;
	private String room;
	private String type;

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getRoom() {
		return room;
	}

	public void setRoom(String room) {
		this.room = room;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "ChatMessage{" +
				"sender='" + sender + '\'' +
				", content='" + content + '\'' +
				", room='" + room + '\'' +
				", type='" + type + '\'' +
				'}';
	}
}