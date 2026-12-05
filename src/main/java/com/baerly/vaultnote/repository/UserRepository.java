package com.baerly.vaultnote.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

@Repository
public class UserRepository {
	private final JdbcTemplate template;

	public UserRepository(JdbcTemplate jdbcTemplate) {
		this.template=jdbcTemplate;
	}

	public List<Map<String, Object>> findByUsernameAndPassword(String username, String password) {
		String sql = "SELECT Id, Username, Role FROM Users WHERE Username = ? AND Password = ?";
		return template.queryForList(sql,username,password);
	}

	public boolean existsByName(String username) {
		String sql = "SELECT Username FROM Users WHERE Username = ?";
		Integer count = template.queryForObject(sql, Integer.class, username);
		return count != null && count > 0;
	}

	public void createUser(String username, String password, String bio) {
		String sql = "INSERT INTO Users(Username, Password, Bio, Role) VALUES (?, ?, ?, User)";
		template.update(sql,username, password,bio == null ? "" : bio);
	}

	public List<Map<String, Object>> findById(String Id) {
		String sql = "SELECT Id, Username, Bio, Role FROM Users WHERE Id = ?";
		return template.queryForList(sql, Id);
	}

	public void updateBio(String id, String bio) {
		String sql = "UPDATE Users SET Bio = ?";
		template.update(sql, bio == null ? "" : bio, id);
	}

}
