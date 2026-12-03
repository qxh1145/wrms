package com.cfrms.archfixtures.bad.jpacascadeall.modules.a;

import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class BadCascadeAllEntity {
	@Id
	private UUID id;

	@OneToOne(cascade = CascadeType.ALL)
	private DetailEntity detail;

	@Entity
	static class DetailEntity {
		@Id
		private UUID id;
	}
}
