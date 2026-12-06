package com.baerly.vaultnote.dto;

public class NoteDtos {
	private NoteDtos() {}
	public record NoteRequest(String title, String content, boolean isPrivate) {}
}
