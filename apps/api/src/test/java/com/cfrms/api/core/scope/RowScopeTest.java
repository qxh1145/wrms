package com.cfrms.api.core.scope;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

class RowScopeTest {

	private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
	private static final UUID SESSION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

	@Test
	void buildsParameterizedPredicatesPerRole() {
		ScopePredicate resident = RowScope.forResident(actor(Role.RESIDENT, ClientType.MINI_APP), "r.resident_id");
		assertThat(resident.sql()).isEqualTo("r.resident_id = :" + RowScope.ACTOR_ID_PARAM);
		assertThat(resident.params()).containsEntry(RowScope.ACTOR_ID_PARAM, USER_ID);

		ScopePredicate assignee = RowScope.forAssignee(actor(Role.TASK_ASSIGNEE, ClientType.MOBILE), "t.assignee_id");
		assertThat(assignee.sql()).isEqualTo("t.assignee_id = :" + RowScope.ACTOR_ID_PARAM);
		assertThat(assignee.params()).containsEntry(RowScope.ACTOR_ID_PARAM, USER_ID);

		ScopePredicate officer = RowScope.forOfficer(actor(Role.WARD_OFFICER, ClientType.WEB), "g.owner_officer_id");
		assertThat(officer.sql()).isEqualTo("g.owner_officer_id = :" + RowScope.ACTOR_ID_PARAM);
		assertThat(officer.params()).containsEntry(RowScope.ACTOR_ID_PARAM, USER_ID);

		ScopePredicate leader = RowScope.forOfficer(actor(Role.WARD_LEADER, ClientType.WEB), "g.owner_officer_id");
		assertThat(leader.sql()).isEqualTo("1 = 1");
		assertThat(leader.params()).isEmpty();

		ScopePredicate admin = RowScope.forAdmin(actor(Role.ADMIN, ClientType.WEB));
		assertThat(admin.sql()).isEqualTo("1 = 1");
		assertThat(admin.params()).isEmpty();
	}

	@Test
	void rejectsWrongRoleAndUnsafeColumnIdentifiers() {
		assertThatThrownBy(() -> RowScope.forResident(actor(Role.ADMIN, ClientType.WEB), "resident_id"))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.FORBIDDEN);

		assertThatThrownBy(() -> RowScope.forOfficer(null, "owner_officer_id"))
			.isInstanceOf(BusinessException.class)
			.extracting(ex -> ((BusinessException) ex).getCode())
			.isEqualTo(ApiErrorCode.UNAUTHENTICATED);

		assertThatThrownBy(() -> RowScope.forResident(actor(Role.RESIDENT, ClientType.MINI_APP), "resident_id; DROP TABLE"))
			.isInstanceOf(IllegalArgumentException.class);
	}

	private static AuthenticatedActor actor(Role role, ClientType clientType) {
		return new AuthenticatedActor(USER_ID, role, clientType, SESSION_ID);
	}
}
