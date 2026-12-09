package com.baerly.vaultnote.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class UserRepository {
	private final JdbcTemplate template;

	public UserRepository(JdbcTemplate jdbcTemplate) {
		this.template=jdbcTemplate;
	}


	public boolean existsByName(String username) {
		String sql = "SELECT COUNT(*) FROM Users WHERE Username = ?";
		Integer count = template.queryForObject(sql, Integer.class, username);
		return count != null && count > 0;
	}

	public void createUser(String username, String passwordHash, String bio) {
		String sql = "INSERT INTO Users(Username, Password, Bio, Role) VALUES (?, ?, ?, 'USER')";
		template.update(sql, username, passwordHash, bio == null ? "" : bio);
	}

	public List<Map<String, Object>> findByUsername(String username) {
		String sql = "SELECT Id, Username, Password, Role FROM Users WHERE Username = ?";
		return template.queryForList(sql, username);
	}

	public List<Map<String, Object>> findById(int Id) {
		String sql = "SELECT Id, Username, Bio, Role FROM Users WHERE Id = ?";
		return template.queryForList(sql, Id);
	}

	public void updateBio(int id, String bio) {
		String sql = "UPDATE Users SET Bio = ? WHERE Id = ?";
		template.update(sql, bio == null ? "" : bio, id);
	}

}