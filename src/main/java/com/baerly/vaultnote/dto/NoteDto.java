package com.baerly.vaultnote.dto;

public class NoteDto {
	private NoteDto() {}
	public record NoteRequest(String title, String context, boolean isPrivate) {}
}
