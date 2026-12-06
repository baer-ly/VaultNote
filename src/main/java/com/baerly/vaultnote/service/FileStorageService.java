package com.baerly.vaultnote.service;


import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FileStorageService {
	private static final Path UPLOAD_ROOT = Path.of("uploads").toAbsolutePath().normalize();

	public String saveFile(String originalFilename, byte[] content) throws IOException {
		Path targetPath = resolveSafePath(originalFilename);
		Files.createDirectories(UPLOAD_ROOT);
		Files.write(targetPath, content);
		return targetPath.getFileName().toString();
	}

	public byte[] loadFile(String filename) throws IOException {
		Path targetPath = resolveSafePath(filename);
		if (Files.notExists(targetPath) || Files.isDirectory(targetPath)) {
			return null;
		}
		return Files.readAllBytes(targetPath);
	}

	private Path resolveSafePath(String filename) {
		if (filename == null || filename.isBlank()) {
			throw new IllegalArgumentException("Filename cannot be null or blank");
		}
		Path targetPath = UPLOAD_ROOT.resolve(filename).normalize();
		if (!targetPath.startsWith(UPLOAD_ROOT)) {
			throw new SecurityException("Invalid file path");
		}
		return targetPath;
	}
}
