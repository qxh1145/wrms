package com.cfrms.archfixtures.bad.jpacascaderemove.modules.a;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class BadCascadeRemoveEntity {
	@Id
	private UUID id;

	@OneToMany(cascade = CascadeType.REMOVE)
	private List<ChildEntity> children;

	@Entity
	static class ChildEntity {
		@Id
		private UUID id;
	}
}
