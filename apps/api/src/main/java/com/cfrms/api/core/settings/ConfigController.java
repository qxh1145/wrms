package com.cfrms.api.core.settings;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.calendar.WorkingDayCalendar;
import com.cfrms.api.core.error.ApiError;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.openapi.OpenApiConfiguration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Exposes role-scoped non-secret configuration, ward boundary GeoJSON, and deployment
 * metadata ({@code sourceUrl}, {@code commit}) for authenticated callers (AD-16, AD-21,
 * AD-23 rule 2).
 */
@RestController
@RequestMapping("/api/v1/config")
@Tag(name = "Config")
public class ConfigController {

	private final SettingsService settingsService;
	private final BoundaryService boundaryService;
	private final DeploymentMetadataService deploymentMetadataService;
	private final WorkingDayCalendar workingDayCalendar;
	private final DeploymentConfigProperties deploymentConfigProperties;

	public ConfigController(
			SettingsService settingsService,
			BoundaryService boundaryService,
			DeploymentMetadataService deploymentMetadataService,
			WorkingDayCalendar workingDayCalendar,
			DeploymentConfigProperties deploymentConfigProperties) {
		this.settingsService = settingsService;
		this.boundaryService = boundaryService;
		this.deploymentMetadataService = deploymentMetadataService;
		this.workingDayCalendar = workingDayCalendar;
		this.deploymentConfigProperties = deploymentConfigProperties;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Client configuration projection", description = "Returns role-scoped non-secret configuration, deployment metadata, and ward boundary GeoJSON.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Configuration projection for caller role",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ConfigProjectionResponse.class))),
		@ApiResponse(responseCode = "401", description = "Unauthenticated caller",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
				schema = @Schema(implementation = ApiError.class, name = OpenApiConfiguration.API_ERROR_SCHEMA)))
	})
	public ConfigProjectionResponse getConfig(@AuthenticationPrincipal AuthenticatedActor actor) {
		if (actor == null) {
			throw new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED);
		}
		Role role = actor.role();
		Map<SettingKey, String> settings = settingsService.snapshot();

		int maxPhotosPerReport = Integer.parseInt(requireValue(settings, SettingKey.MAX_PHOTOS_PER_REPORT));
		int maxUploadSizeMb = Integer.parseInt(requireValue(settings, SettingKey.MAX_UPLOAD_SIZE_MB));

		String minMobileAppVersion = (role == Role.TASK_ASSIGNEE || role == Role.ADMIN)
			? requireValue(settings, SettingKey.MIN_MOBILE_APP_VERSION)
			: null;

		boolean isOfficerOrAdmin = role == Role.WARD_OFFICER || role == Role.WARD_LEADER || role == Role.ADMIN;
		Integer defaultProcessingWorkingDays = isOfficerOrAdmin
			? Integer.parseInt(requireValue(settings, SettingKey.DEFAULT_PROCESSING_WORKING_DAYS))
			: null;
		String nightWindowStart = isOfficerOrAdmin ? requireValue(settings, SettingKey.NIGHT_WINDOW_START) : null;
		String nightWindowEnd = isOfficerOrAdmin ? requireValue(settings, SettingKey.NIGHT_WINDOW_END) : null;
		Integer duplicateRadiusMeters = isOfficerOrAdmin
			? Integer.parseInt(requireValue(settings, SettingKey.DUPLICATE_RADIUS_METERS))
			: null;
		List<LocalDate> holidays = isOfficerOrAdmin ? settingsService.getHolidays(settings) : null;
		List<LocalDate> compensatoryWorkdays = isOfficerOrAdmin
			? settingsService.getCompensatoryWorkdays(settings)
			: null;

		Integer retentionYears = role == Role.ADMIN
			? Integer.parseInt(requireValue(settings, SettingKey.RETENTION_YEARS))
			: null;
		String residentPhoneSource = role == Role.RESIDENT
			? deploymentConfigProperties.resolvedResidentPhoneSource().name()
			: null;

		return new ConfigProjectionResponse(
			role.name(),
			deploymentMetadataService.sourceUrl(),
			deploymentMetadataService.commit(),
			workingDayCalendar.zoneId(),
			maxPhotosPerReport,
			maxUploadSizeMb,
			minMobileAppVersion,
			defaultProcessingWorkingDays,
			nightWindowStart,
			nightWindowEnd,
			duplicateRadiusMeters,
			holidays,
			compensatoryWorkdays,
			retentionYears,
			boundaryService.boundaryGeoJson(),
			residentPhoneSource
		);
	}

	private static String requireValue(Map<SettingKey, String> settings, SettingKey key) {
		String val = settings.get(key);
		if (val == null) {
			throw new IllegalStateException("Missing setting value for key: " + key.key());
		}
		return val;
	}
}
