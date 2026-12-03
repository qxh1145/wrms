package com.cfrms.archfixtures.bad.datetimeentity.modules.a;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class BadDateTimeEntity {
	@Id
	private UUID id;

	private LocalDateTime occurredAt;
}
