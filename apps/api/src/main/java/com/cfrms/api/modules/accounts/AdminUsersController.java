package com.cfrms.api.modules.accounts;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.openapi.OpenApiConfiguration;
import com.cfrms.api.core.pagination.PageResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Admin endpoints for creating, listing, reading, updating, locking, unlocking, and resetting
 * passwords for staff accounts (Stories 1.4 &amp; 1.5).
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Admin Users")
public class AdminUsersController {

	private final AdminUsersQueryUseCase queryUseCase;
	private final AdminCreateUserUseCase createUseCase;
	private final AdminUpdateUserUseCase updateUseCase;
	private final AdminAccountLockUseCase lockUseCase;
	private final AdminResetPasswordUseCase resetPasswordUseCase;

	public AdminUsersController(
		AdminUsersQueryUseCase queryUseCase,
		AdminCreateUserUseCase createUseCase,
		AdminUpdateUserUseCase updateUseCase,
		AdminAccountLockUseCase lockUseCase,
		AdminResetPasswordUseCase resetPasswordUseCase
	) {
		this.queryUseCase = queryUseCase;
		this.createUseCase = createUseCase;
		this.updateUseCase = updateUseCase;
		this.lockUseCase = lockUseCase;
		this.resetPasswordUseCase = resetPasswordUseCase;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminUsers",
		summary = "List staff accounts",
		description = "Returns a paginated list of staff accounts excluding RESIDENT users, filterable by role, unitId, and locked status."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Paginated staff accounts"),
		@ApiResponse(responseCode = "400", description = "Invalid pagination or filter parameters",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public PageResult<AdminUserResponse> listUsers(
		@Parameter(description = "Optional role filter")
		@RequestParam(required = false) Role role,
		@Parameter(description = "Optional processing unit filter")
		@RequestParam(required = false) UUID unitId,
		@Parameter(description = "Optional lock status filter")
		@RequestParam(required = false) Boolean locked,
		@Parameter(description = "1-based page number", schema = @Schema(type = "integer", format = "int32", minimum = "1", defaultValue = "1"))
		@RequestParam(defaultValue = "1") int page,
		@Parameter(description = "Items per page (1-100)", schema = @Schema(type = "integer", format = "int32", minimum = "1", maximum = "100", defaultValue = "20"))
		@RequestParam(defaultValue = "20") int pageSize
	) {
		return queryUseCase.listUsers(role, unitId, locked, page, pageSize);
	}

	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "getAdminUser",
		summary = "Get staff account details",
		description = "Returns details for a non-resident user by id, or 404 when not found or RESIDENT."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Staff account details",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Staff account not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUserResponse getUser(@PathVariable UUID id) {
		return queryUseCase.getUser(id);
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "createAdminUser",
		summary = "Create staff account",
		description = "Creates a WARD_OFFICER, WARD_LEADER, TASK_ASSIGNEE, or ADMIN account with an initial password requiring change on first login."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Staff account created",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Username already exists",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<AdminUserResponse> createUser(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@Valid @RequestBody AdminCreateUserRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		AdminUserResponse created = createUseCase.createUser(actor, request);
		return ResponseEntity.created(URI.create("/api/v1/admin/users/" + created.id())).body(created);
	}

	@PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "updateAdminUser",
		summary = "Update staff account",
		description = "Updates a staff account's fullName, position, and (for TASK_ASSIGNEE) unitId. Username, role, and self-service profile fields cannot be edited."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Staff account updated",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed or disallowed fields sent",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Staff account not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUserResponse updateUser(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id,
		@Valid @RequestBody AdminUpdateUserRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return updateUseCase.updateUser(actor, id, request);
	}

	@PostMapping(value = "/{id}/lock", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "lockAdminUser",
		summary = "Lock staff account",
		description = "Locks a staff account, revokes all active sessions and push device tokens, and records an ACCOUNT_LOCKED history event."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Staff account locked",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Staff account not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Account already locked or admin attempted self-lock",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUserResponse lockUser(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return lockUseCase.lockUser(actor, id);
	}

	@PostMapping(value = "/{id}/unlock", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "unlockAdminUser",
		summary = "Unlock staff account",
		description = "Clears lockedAt on a locked staff account so it can sign in again with its existing password, and records an ACCOUNT_UNLOCKED history event."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Staff account unlocked",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Staff account not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Account is not locked",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUserResponse unlockUser(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return lockUseCase.unlockUser(actor, id);
	}

	@PostMapping(value = "/{id}/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "resetAdminUserPassword",
		summary = "Reset staff account password",
		description = "Stores a new Argon2id password hash, forces password change on next login, clears failed login attempts and temporary lockout, revokes all active sessions, and records an ACCOUNT_PASSWORD_RESET history event."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Staff account password reset",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminUserResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Staff account not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Admin attempted to reset own password",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminUserResponse resetPassword(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id,
		@Valid @RequestBody AdminResetPasswordRequest request
	) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		return resetPasswordUseCase.resetPassword(actor, id, request);
	}
}
