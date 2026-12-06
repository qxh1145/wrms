package com.cfrms.api.core.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Component;

/**
 * Private disk blob store behind {@link StorageService} (Story 0.10 / AD-14 rule 8).
 */
@Component
class LocalDiskBlobStore {

	private final Path rootDir;

	LocalDiskBlobStore(StorageProperties properties) {
		this.rootDir = properties.rootDir().toAbsolutePath().normalize();
	}

	void write(String storageKey, byte[] content) {
		Path target = resolveSafe(storageKey);
		try {
			Files.createDirectories(target.getParent());
			Path tmp = Files.createTempFile(target.getParent(), "upload-", ".tmp");
			try {
				Files.write(tmp, content);
				Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
			}
			finally {
				Files.deleteIfExists(tmp);
			}
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Failed to write image blob for key " + storageKey, ex);
		}
	}

	byte[] read(String storageKey) {
		Path target = resolveSafe(storageKey);
		if (!Files.isRegularFile(target)) {
			return null;
		}
		try {
			return Files.readAllBytes(target);
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Failed to read image blob for key " + storageKey, ex);
		}
	}

	void deleteIfExists(String storageKey) {
		if (storageKey == null || storageKey.isBlank()) {
			return;
		}
		Path target = resolveSafe(storageKey);
		try {
			Files.deleteIfExists(target);
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Failed to delete image blob for key " + storageKey, ex);
		}
	}

	private Path resolveSafe(String storageKey) {
		if (storageKey == null || storageKey.isBlank()) {
			throw new IllegalArgumentException("Storage key must not be blank");
		}
		Path resolved = rootDir.resolve(storageKey).normalize();
		if (resolved.equals(rootDir) || !resolved.startsWith(rootDir)) {
			throw new IllegalArgumentException("Invalid storage key path traversal attempt: " + storageKey);
		}
		return resolved;
	}
}
