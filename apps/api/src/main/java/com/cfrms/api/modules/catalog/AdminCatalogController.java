package com.cfrms.api.modules.catalog;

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
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Admin management of domains and categories (FR-4). Rows are hidden, never deleted.
 */
@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin Catalog")
public class AdminCatalogController {

	private final AdminCatalogQueryUseCase adminCatalogQueryUseCase;
	private final AdminCatalogCommandUseCase adminCatalogCommandUseCase;

	public AdminCatalogController(
		AdminCatalogQueryUseCase adminCatalogQueryUseCase,
		AdminCatalogCommandUseCase adminCatalogCommandUseCase
	) {
		this.adminCatalogQueryUseCase = adminCatalogQueryUseCase;
		this.adminCatalogCommandUseCase = adminCatalogCommandUseCase;
	}

	@GetMapping(value = "/domains", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
		operationId = "listAdminDomains",
		summary = "List domains with categories",
		description = "Returns all domains and categories, including hidden rows, with the pilot-domain flag."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "All domains with their categories",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = AdminDomainsResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public AdminDomainsResponse listDomains() {
		return adminCatalogQueryUseCase.listDomains();
	}

	@PostMapping(value = "/domains", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "createAdminDomain", summary = "Create domain")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Domain created"),
		@ApiResponse(responseCode = "400", description = "Validation failed",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Domain code already exists",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> createDomain(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestBody AdminCreateDomainRequest request
	) {
		UUID id = adminCatalogCommandUseCase.createDomain(actor, request);
		return ResponseEntity.created(URI.create("/api/v1/admin/domains/" + id)).build();
	}

	@PatchMapping(value = "/domains/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "updateAdminDomain", summary = "Rename domain")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Domain updated"),
		@ApiResponse(responseCode = "400", description = "Validation failed or code is immutable",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Domain not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> updateDomain(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id,
		@RequestBody AdminUpdateDomainRequest request
	) {
		adminCatalogCommandUseCase.updateDomain(actor, id, request);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/domains/{id}/hide")
	@Operation(operationId = "hideAdminDomain", summary = "Hide domain")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Domain hidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Domain not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Domain is the pilot domain or is already hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> hideDomain(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminCatalogCommandUseCase.hideDomain(actor, id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/domains/{id}/unhide")
	@Operation(operationId = "unhideAdminDomain", summary = "Unhide domain")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Domain unhidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Domain not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Domain is not hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> unhideDomain(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminCatalogCommandUseCase.unhideDomain(actor, id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping(value = "/categories", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "createAdminCategory", summary = "Create category with a server-generated code")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Category created"),
		@ApiResponse(responseCode = "400", description = "Validation failed or domain does not exist",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> createCategory(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@RequestBody AdminCreateCategoryRequest request
	) {
		UUID id = adminCatalogCommandUseCase.createCategory(actor, request);
		return ResponseEntity.created(URI.create("/api/v1/admin/categories/" + id)).build();
	}

	@PatchMapping(value = "/categories/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "updateAdminCategory", summary = "Rename category")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Category updated"),
		@ApiResponse(responseCode = "400", description = "Validation failed or category cannot change domain",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Category not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> updateCategory(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id,
		@RequestBody AdminUpdateCategoryRequest request
	) {
		adminCatalogCommandUseCase.updateCategory(actor, id, request);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/categories/{id}/hide")
	@Operation(operationId = "hideAdminCategory", summary = "Hide category")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Category hidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Category not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Category is already hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> hideCategory(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminCatalogCommandUseCase.hideCategory(actor, id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/categories/{id}/unhide")
	@Operation(operationId = "unhideAdminCategory", summary = "Unhide category")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Category unhidden"),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "403", description = "Caller is not an admin or password change is pending",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "404", description = "Category not found",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA))),
		@ApiResponse(responseCode = "409", description = "Category is not hidden",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ResponseEntity<Void> unhideCategory(
		@AuthenticationPrincipal AuthenticatedActor actor,
		@PathVariable UUID id
	) {
		adminCatalogCommandUseCase.unhideCategory(actor, id);
		return ResponseEntity.noContent().build();
	}
}
