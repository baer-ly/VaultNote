package com.baerly.vaultnote.config;


import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class DataSeeder {
	private final JdbcTemplate jdbcTemplate;

	public DataSeeder(JdbcTemplate jdbc) {
		this.jdbcTemplate = jdbc;
	}
// The resetAndSeed is used at start up of the in memory DB
//
	@PostConstruct
	public void resetAndSeed() throws Exception{
		Path dirPath = Path.of("uploads");
		Files.createDirectories(dirPath);
		Files.writeString(Path.of("uploads/welcome.txt"), "Welcome to VaultNote");
		jdbcTemplate.execute("DROP TABLE IF EXISTS Notes");
		jdbcTemplate.execute("DROP TABLE IF EXISTS Users");
//		Creating the database tables
		jdbcTemplate.execute("""
					CREATE TABLE IF NOT EXISTS Users(
					    Id INTEGER PRIMARY KEY,
					    Username VARCHAR(50),
					    Password VARCHAR(50),
					    Bio VARCHAR(255),
					    Role VARCHAR(20)
					)
					""");
		jdbcTemplate.execute("""
					CREATE TABLE IF NOT EXISTS Notes(
					    Id INTEGER PRIMARY KEY,
					    OwnerId INTEGER,
					    Title VARCHAR(100),
					    Content VARCHAR(255),
					    IsPrivate INTEGER
					)
					""");

		// Insert seed users (Id, Username, Password, Bio, Role)
		jdbcTemplate.update("INSERT INTO Users VALUES (?, ?, ?, ?, ?)",
				1, "admin", "Admin123!", "System Administrator", "ADMIN");
		jdbcTemplate.update("INSERT INTO Users VALUES (?, ?, ?, ?, ?)",
				2, "alice", "Alice123!", "Security Analyst", "USER");
		jdbcTemplate.update("INSERT INTO Users VALUES (?, ?, ?, ?, ?)",
				3, "bob", "Bob123!", "Backend Developer", "USER");

		// Insert seed notes (Id, OwnerId, Title, Content, IsPrivate)
		jdbcTemplate.update("INSERT INTO Notes VALUES (?, ?, ?, ?, ?)",
				1, 1, "Admin Secrets", "Prod DB Password: P@ssw0rd_Pr0d!", 1);
		jdbcTemplate.update("INSERT INTO Notes VALUES (?, ?, ?, ?, ?)",
				2, 2, "Alice Q3 Audit", "Found IDOR in legacy billing API.", 1);
		jdbcTemplate.update("INSERT INTO Notes VALUES (?, ?, ?, ?, ?)",
				3, 3, "Bob Todo", "Fix SQL concatenation before release.", 0);
	}


}
