package com.cfrms.archfixtures.bad.jpasqlrestriction.modules.a;

import java.util.UUID;

import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@SQLRestriction("deleted_at IS NULL")
public class BadSqlRestrictionEntity {
	@Id
	private UUID id;
}
