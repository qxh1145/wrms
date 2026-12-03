package com.cfrms.archfixtures.bad.jpaversion.modules.a;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class BadVersionEntity {
	@Id
	private UUID id;

	@Version
	private long version;
}
