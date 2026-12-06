package com.baerly.vaultnote.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class NoteRepository {
	private final JdbcTemplate template;

	public NoteRepository(JdbcTemplate jdbcTemplate) {
		this.template = jdbcTemplate;
	}

	public void createNote(int ownerId, String title, String content, boolean isPrivate){
		String sql = "INSERT INTO Notes(OwnerId, Title, Content, IsPrivate) VALUES(?, ?, ?, ?)";
		template.update(sql,ownerId,title,content,isPrivate);
	}

	public List<Map<String, Object>> findById(int id) {
		String sql = "SELECT Id, OwnerId, Title, Content, IsPrivate FROM Notes WHERE Id = ?";
		return template.queryForList(sql, id);
	}

	public void updateNote(int id, String title, String content, boolean isPrivate) {
		String sql = "UPDATE Notes SET Title = ?, Content = ?, IsPrivate = ? WHERE id = ?";
		template.update(sql,title,content,isPrivate,id);
	}

	public void deleteNote(int id) {
		String sql = "DELETE FROM Notes WHERE Id = ?";
		template.update(sql, id);
	}

	public List<Map<String, Object>> searchPublicNotes(String query) {
		String sql = "SELECT Id, OwnerId, Title, Content, IsPrivate FROM Notes WHERE IsPrivate = false AND LOWER(Title) LIKE LOWER(?)";
		String searchPattern = "%" + (query == null ? "" : query.trim()) + "%";
		return template.queryForList(sql, searchPattern);
	}

}
