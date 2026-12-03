package com.cfrms.archfixtures.bad.jpaorphan.modules.a;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class BadOrphanRemovalEntity {
	@Id
	private UUID id;

	@OneToMany(orphanRemoval = true)
	private List<OrphanChildEntity> children;

	@Entity
	static class OrphanChildEntity {
		@Id
		private UUID id;
	}
}
