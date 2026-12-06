package com.cfrms.api.core.storage;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Private image metadata record owned exclusively by {@code core/storage} (AD-14, AD-15).
 */
@Entity
@Table(name = "image")
class ImageEntity {

	@Id
	private UUID id;

	@Column(name = "storage_key", nullable = false, unique = true)
	private String storageKey;

	@Column(name = "uploader_id", nullable = false)
	private UUID uploaderId;

	@Enumerated(EnumType.STRING)
	@Column(name = "source", nullable = false)
	private ImageSource source;

	@Column(name = "content_type", nullable = false)
	private String contentType;

	@Column(name = "size_bytes", nullable = false)
	private long sizeBytes;

	@Column(name = "width", nullable = false)
	private int width;

	@Column(name = "height", nullable = false)
	private int height;

	@Column(name = "captured_at")
	private Instant capturedAt;

	@Column(name = "lat")
	private Double lat;

	@Column(name = "lng")
	private Double lng;

	@Column(name = "received_at", nullable = false)
	private Instant receivedAt;

	@Column(name = "hidden_at")
	private Instant hiddenAt;

	@Column(name = "purge_after")
	private Instant purgeAfter;

	@Column(name = "cleaned_at")
	private Instant cleanedAt;

	protected ImageEntity() {
	}

	ImageEntity(
			UUID id,
			String storageKey,
			UUID uploaderId,
			ImageSource source,
			String contentType,
			long sizeBytes,
			int width,
			int height,
			Instant capturedAt,
			Double lat,
			Double lng,
			Instant receivedAt) {
		this.id = id;
		this.storageKey = storageKey;
		this.uploaderId = uploaderId;
		this.source = source;
		this.contentType = contentType;
		this.sizeBytes = sizeBytes;
		this.width = width;
		this.height = height;
		this.capturedAt = capturedAt;
		this.lat = lat;
		this.lng = lng;
		this.receivedAt = receivedAt;
	}

	UUID getId() {
		return id;
	}

	String getStorageKey() {
		return storageKey;
	}

	UUID getUploaderId() {
		return uploaderId;
	}

	ImageSource getSource() {
		return source;
	}

	String getContentType() {
		return contentType;
	}

	long getSizeBytes() {
		return sizeBytes;
	}

	int getWidth() {
		return width;
	}

	int getHeight() {
		return height;
	}

	Instant getCapturedAt() {
		return capturedAt;
	}

	Double getLat() {
		return lat;
	}

	Double getLng() {
		return lng;
	}

	Instant getReceivedAt() {
		return receivedAt;
	}

	Instant getHiddenAt() {
		return hiddenAt;
	}

	Instant getPurgeAfter() {
		return purgeAfter;
	}

	Instant getCleanedAt() {
		return cleanedAt;
	}

	void markHidden(Instant hiddenAt, Instant purgeAfter) {
		this.hiddenAt = hiddenAt;
		this.purgeAfter = purgeAfter;
	}

	void markCleaned(Instant cleanedAt) {
		this.cleanedAt = cleanedAt;
	}
}
