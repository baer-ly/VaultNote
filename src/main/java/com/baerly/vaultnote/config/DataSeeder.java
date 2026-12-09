package com.baerly.vaultnote.config;


import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class DataSeeder {
	private final JdbcTemplate jdbcTemplate;

	public DataSeeder(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
		this.jdbcTemplate = jdbc;
		this.passwordEncoder = passwordEncoder;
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
					    Id INTEGER AUTO_INCREMENT PRIMARY KEY,
					    Username VARCHAR(50) UNIQUE ,
					    Password VARCHAR(50),
					    Bio VARCHAR(255),
					    Role VARCHAR(20)
					)
					""");
		jdbcTemplate.execute("""
					CREATE TABLE IF NOT EXISTS Notes(
					    Id INTEGER AUTO_INCREMENT PRIMARY KEY,
					    OwnerId INTEGER,
					    Title VARCHAR(100),
					    Content VARCHAR(255),
					    IsPrivate BOOLEAN
					)
					""");

		// Insert seed users (Id, Username, Password, Bio, Role)
		jdbcTemplate.update("INSERT INTO Users (Username, Password, Bio, Role) VALUES (?, ?, ?, ?)",
				"admin", passwordEncoder.encode("Admin123!"), "System Administrator", "ADMIN");
		jdbcTemplate.update("INSERT INTO Users (Username, Password, Bio, Role) VALUES (?, ?, ?, ?)",
				"alice", passwordEncoder.encode("Alice123!"), "Security Analyst", "USER");
		jdbcTemplate.update("INSERT INTO Users (Username, Password, Bio, Role) VALUES (?, ?, ?, ?)",
				"bob", passwordEncoder.encode("Bob123!"), "Backend Developer", "USER");


		// Insert seed notes (Id, OwnerId, Title, Content, IsPrivate)
		jdbcTemplate.update("INSERT INTO Notes (OwnerId, Title, Content, IsPrivate) VALUES (?, ?, ?, ?)",
				1, "Admin Secrets", "Prod DB Password: P@ssw0rd_Pr0d!", true);
		jdbcTemplate.update("INSERT INTO Notes (OwnerId, Title, Content, IsPrivate) VALUES (?, ?, ?, ?)",
				2, "Alice Q3 Audit", "Found IDOR in legacy billing API.", true);
		jdbcTemplate.update("INSERT INTO Notes (OwnerId, Title, Content, IsPrivate) VALUES (?, ?, ?, ?)",
				3, "Bob Todo", "Fix SQL concatenation before release.", false);

	}


}
