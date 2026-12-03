package com.cfrms.archfixtures.bad.entityleak.modules.a;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class OwnedEntity {
	@Id
	private UUID id;
}
