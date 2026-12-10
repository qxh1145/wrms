package com.cfrms.api.core.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Fixed system roles (PRD §4, Consistency Conventions).
 */
@Schema(name = "Role", description = "Fixed system role")
public enum Role {

	RESIDENT(ClientType.MINI_APP),
	TASK_ASSIGNEE(ClientType.MOBILE),
	WARD_OFFICER(ClientType.WEB),
	WARD_LEADER(ClientType.WEB),
	ADMIN(ClientType.WEB);

	private final ClientType expectedClientType;

	Role(ClientType expectedClientType) {
		this.expectedClientType = expectedClientType;
	}

	public ClientType expectedClientType() {
		return expectedClientType;
	}

	public String authority() {
		return "ROLE_" + name();
	}
}
