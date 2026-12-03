package com.cfrms.archfixtures.bad.jpasoftdelete.modules.a;

import java.util.UUID;

import org.hibernate.annotations.SoftDelete;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@SoftDelete
public class BadSoftDeleteEntity {
	@Id
	private UUID id;
}
