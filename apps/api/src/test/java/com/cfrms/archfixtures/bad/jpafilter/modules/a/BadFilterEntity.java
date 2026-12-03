package com.cfrms.archfixtures.bad.jpafilter.modules.a;

import java.util.UUID;

import org.hibernate.annotations.Filter;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@Filter(name = "activeFilter")
public class BadFilterEntity {
	@Id
	private UUID id;
}
