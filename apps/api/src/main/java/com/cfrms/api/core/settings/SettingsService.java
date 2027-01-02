package com.cfrms.api.core.settings;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.unit.DataSize;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Runtime settings loader, startup seed synchronizer, strict value validator, and typed
 * accessor (AD-16).
 */
@Service
public class SettingsService {

	private static final String DEFAULT_SEED_RESOURCE = "config/seed/settings-default.json";
	private static final long BYTES_PER_MIB = 1024L * 1024L;
	private static final int DEFAULT_MAX_UPLOAD_SIZE_MB = 100;
	private static final DateTimeFormatter HH_MM_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")
		.withResolverStyle(ResolverStyle.STRICT);
	private static final Map<SettingKey, Integer> MAX_INT_VALUES = Map.ofEntries(
		Map.entry(SettingKey.DEFAULT_PROCESSING_WORKING_DAYS, 365),
		Map.entry(SettingKey.DUPLICATE_RADIUS_METERS, 10_000),
		Map.entry(SettingKey.MAX_PHOTOS_PER_REPORT, 50),
		Map.entry(SettingKey.MAX_IMAGE_PIXELS, 200_000_000),
		Map.entry(SettingKey.UPLOAD_DAILY_LIMIT, 5_000),
		Map.entry(SettingKey.UPLOAD_DAILY_QUOTA_MB, 10_000),
		Map.entry(SettingKey.SIGNED_URL_TTL_SECONDS, 3_600),
		Map.entry(SettingKey.REVEAL_SIGNED_URL_TTL_SECONDS, 600),
		Map.entry(SettingKey.UNATTACHED_UPLOAD_TTL_HOURS, 720),
		Map.entry(SettingKey.JOB_BATCH_LIMIT, 1_000),
		Map.entry(SettingKey.HIDDEN_DATA_RETENTION_DAYS, 3_650),
		Map.entry(SettingKey.RETENTION_YEARS, 20),
		Map.entry(SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE, 1_000),
		Map.entry(SettingKey.MINI_APP_SESSION_TTL_DAYS, 365)
	);

	private final SettingRepository settingRepository;
	private final HistoryService historyService;
	private final JsonMapper jsonMapper;
	private final Clock clock;
	private final TransactionTemplate writeTx;
	private final int maxUploadSizeMb;

	public SettingsService(
			SettingRepository settingRepository,
			HistoryService historyService,
			JsonMapper jsonMapper,
			Clock clock,
			PlatformTransactionManager transactionManager,
			@Value("${spring.servlet.multipart.max-file-size:25MB}") DataSize multipartMaxFileSize,
			@Value("${spring.servlet.multipart.max-request-size:25MB}") DataSize multipartMaxRequestSize) {
		this.settingRepository = settingRepository;
		this.historyService = historyService;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
		this.writeTx = new TransactionTemplate(transactionManager);
		this.writeTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		this.writeTx.setReadOnly(false);
		this.maxUploadSizeMb = resolveMaxUploadSizeMb(multipartMaxFileSize, multipartMaxRequestSize);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public int synchronizeAndVerifyAtStartup() {
		List<SettingEntity> existing = settingRepository.findAll();
		Map<SettingKey, String> effectiveValues = new EnumMap<>(SettingKey.class);
		Set<String> existingKeys = new HashSet<>(existing.size());
		for (SettingEntity entity : existing) {
			String key = entity.getKey();
			SettingKey settingKey = SettingKey.fromKey(key)
				.orElseThrow(() -> new IllegalStateException("Unknown setting key found in database: " + key));
			validateSettingValue(settingKey, entity.getValueType(), entity.getValue());
			existingKeys.add(key);
			effectiveValues.put(settingKey, entity.getValue());
		}

		List<SeedEntry> defaults = loadSeedEntries();
		List<SettingEntity> missingEntities = new ArrayList<>();
		for (SeedEntry entry : defaults) {
			SettingKey settingKey = SettingKey.fromKey(entry.key())
				.orElseThrow(() -> new IllegalStateException("Unknown setting key in seed file: " + entry.key()));
			validateSettingValue(settingKey, entry.valueType(), entry.value());
			if (!existingKeys.contains(entry.key())) {
				missingEntities.add(new SettingEntity(
					entry.key(),
					entry.value(),
					entry.valueType(),
					clock.instant()
				));
				effectiveValues.put(settingKey, entry.value());
			}
		}

		validateCrossKeyInvariants(effectiveValues);

		if (!missingEntities.isEmpty()) {
			settingRepository.saveAll(missingEntities);
			historyService.recordConfig(
				HistoryActor.system(),
				new HistoryEventPayload.ConfigSeededPayload(missingEntities.size())
			);
		}
		return missingEntities.size();
	}

	public Map<SettingKey, String> snapshot() {
		Map<SettingKey, String> map = new EnumMap<>(SettingKey.class);
		for (SettingEntity entity : settingRepository.findAll()) {
			SettingKey key = SettingKey.fromKey(entity.getKey())
				.orElseThrow(() -> new IllegalStateException("Unknown setting key found in database: " + entity.getKey()));
			map.put(key, entity.getValue());
		}
		return map;
	}

	public List<AdminSettingItemResponse> listAdminSettings() {
		Map<SettingKey, SettingEntity> byKey = new EnumMap<>(SettingKey.class);
		for (SettingEntity entity : settingRepository.findAll()) {
			SettingKey key = SettingKey.fromKey(entity.getKey())
				.orElseThrow(() -> new IllegalStateException("Unknown setting key found in database: " + entity.getKey()));
			byKey.put(key, entity);
		}
		List<AdminSettingItemResponse> items = new ArrayList<>(SettingKey.values().length);
		for (SettingKey key : SettingKey.values()) {
			SettingEntity entity = byKey.get(key);
			if (entity == null) {
				throw new IllegalStateException("Missing required setting in database: " + key.key());
			}
			items.add(new AdminSettingItemResponse(
				key.key(),
				entity.getValueType(),
				entity.getValue(),
				entity.getUpdatedAt()
			));
		}
		return List.copyOf(items);
	}

	public AdminSettingItemResponse updateAdminSetting(
			AuthenticatedActor actor,
			String rawKey,
			AdminUpdateSettingRequest request) {
		Objects.requireNonNull(actor, "actor");
		SettingKey key = SettingKey.fromKey(rawKey)
			.orElseThrow(() -> new BusinessException(
				ApiErrorCode.NOT_FOUND,
				"Không tìm thấy cấu hình: " + rawKey
			));
		if (key == SettingKey.CONSENT_VERSION) {
			throw validationFailed("Khóa consent_version được hệ thống tự động cập nhật khi thay đổi consent_text.");
		}
		String rawValue = request != null ? request.value() : null;
		String normalizedValue = validateAndNormalizeForUpdate(key, rawValue);

		return writeTx.execute(status -> {
			List<String> keysToLock = switch (key) {
				case CONSENT_TEXT -> List.of(SettingKey.CONSENT_TEXT.key(), SettingKey.CONSENT_VERSION.key());
				case HOLIDAYS, COMPENSATORY_WORKDAYS -> List.of(
					SettingKey.COMPENSATORY_WORKDAYS.key(),
					SettingKey.HOLIDAYS.key()
				);
				default -> List.of(key.key());
			};
			Map<String, SettingEntity> lockedByKey = new HashMap<>(keysToLock.size());
			for (SettingEntity locked : settingRepository.findAllByKeyInForUpdate(keysToLock)) {
				lockedByKey.put(locked.getKey(), locked);
			}

			SettingEntity entity = requireLockedSetting(lockedByKey, key);
			if (key == SettingKey.HOLIDAYS || key == SettingKey.COMPENSATORY_WORKDAYS) {
				SettingKey peerKey = key == SettingKey.HOLIDAYS
					? SettingKey.COMPENSATORY_WORKDAYS
					: SettingKey.HOLIDAYS;
				SettingEntity peerEntity = requireLockedSetting(lockedByKey, peerKey);
				Map<SettingKey, String> effective = new EnumMap<>(SettingKey.class);
				effective.put(key, normalizedValue);
				effective.put(peerKey, peerEntity.getValue());
				validateCrossKeyInvariantsForUpdate(effective);
			}

			String oldValue = entity.getValue();
			if (normalizedValue.equals(oldValue)) {
				return new AdminSettingItemResponse(
					key.key(),
					entity.getValueType(),
					entity.getValue(),
					entity.getUpdatedAt()
				);
			}
			Instant now = clock.instant();
			entity.updateValue(normalizedValue, now);
			settingRepository.save(entity);

			Integer recordedConsentVersion = null;
			if (key == SettingKey.CONSENT_TEXT) {
				SettingEntity versionEntity = requireLockedSetting(lockedByKey, SettingKey.CONSENT_VERSION);
				int currentVersion = Integer.parseInt(versionEntity.getValue().trim());
				int nextVersion = Math.addExact(currentVersion, 1);
				versionEntity.updateValue(Integer.toString(nextVersion), now);
				settingRepository.save(versionEntity);
				recordedConsentVersion = nextVersion;
			}

			historyService.recordConfig(
				HistoryActor.user(actor.userId()),
				new HistoryEventPayload.SettingConfigChangedPayload(
					key.key(),
					oldValue,
					normalizedValue,
					recordedConsentVersion
				)
			);

			return new AdminSettingItemResponse(
				key.key(),
				entity.getValueType(),
				entity.getValue(),
				entity.getUpdatedAt()
			);
		});
	}

	public String getString(SettingKey key) {
		Objects.requireNonNull(key, "key");
		return settingRepository.findById(key.key())
			.map(SettingEntity::getValue)
			.orElseThrow(() -> new IllegalStateException("Missing required setting in database: " + key.key()));
	}

	public int getInt(SettingKey key) {
		return Integer.parseInt(getString(key));
	}

	public List<LocalDate> getHolidays(Map<SettingKey, String> snapshot) {
		return parseDateArray(SettingKey.HOLIDAYS, snapshot.get(SettingKey.HOLIDAYS));
	}

	public List<LocalDate> getCompensatoryWorkdays(Map<SettingKey, String> snapshot) {
		return parseDateArray(SettingKey.COMPENSATORY_WORKDAYS, snapshot.get(SettingKey.COMPENSATORY_WORKDAYS));
	}

	private void validateSettingValue(SettingKey key, SettingValueType actualType, String value) {
		if (key.valueType() != actualType) {
			throw new IllegalStateException(
				"Mismatched valueType for setting '" + key.key() + "': expected " + key.valueType() + ", got " + actualType
			);
		}
		if (value == null) {
			throw new IllegalStateException("Null value for setting '" + key.key() + "'");
		}
		validateAndNormalizeSetting(key, value);
	}

	private String validateAndNormalizeSetting(SettingKey key, String value) {
		return switch (key.valueType()) {
			case INTEGER -> Integer.toString(parsePositiveInt(key, value));
			case BOOLEAN -> parseBoolean(key, value);
			case JSON -> {
				parseDateArray(key, value);
				yield value.trim();
			}
			case STRING -> switch (key) {
				case MIN_MOBILE_APP_VERSION -> {
					SemverVersion.parse(value)
						.orElseThrow(() -> new IllegalStateException(
							"Invalid semver value for setting '" + key.key() + "': " + value
						));
					yield value.trim();
				}
				case NIGHT_WINDOW_START, NIGHT_WINDOW_END -> {
					parseTime(key, value);
					yield value.trim();
				}
				default -> parseNonBlankText(key, value);
			};
		};
	}

	private static SettingEntity requireLockedSetting(
			Map<String, SettingEntity> lockedByKey,
			SettingKey key) {
		SettingEntity entity = lockedByKey.get(key.key());
		if (entity == null) {
			throw new IllegalStateException("Missing required setting in database: " + key.key());
		}
		return entity;
	}

	private String validateAndNormalizeForUpdate(SettingKey key, String rawValue) {
		if (rawValue == null) {
			throw validationFailed("Vui lòng nhập giá trị cấu hình.");
		}
		if (key == SettingKey.CONSENT_VERSION) {
			throw validationFailed(
				"Khóa consent_version được hệ thống tự động cập nhật khi thay đổi consent_text."
			);
		}
		try {
			return validateAndNormalizeSetting(key, rawValue);
		}
		catch (BusinessException ex) {
			throw ex;
		}
		catch (IllegalStateException ex) {
			throw validationFailed(validationMessageForKey(key));
		}
	}

	private String validationMessageForKey(SettingKey key) {
		return switch (key) {
			case MIN_MOBILE_APP_VERSION ->
				"Phiên bản ứng dụng phải đúng định dạng semver MAJOR.MINOR.PATCH (ví dụ 0.1.0).";
			case NIGHT_WINDOW_START, NIGHT_WINDOW_END ->
				"Giờ phải đúng định dạng HH:mm (ví dụ 22:00).";
			case HOLIDAYS, COMPENSATORY_WORKDAYS ->
				"Giá trị phải là mảng JSON chứa các ngày ISO yyyy-MM-dd hợp lệ.";
			case CONSENT_TEXT ->
				"Nội dung đồng ý không được để trống.";
			default -> {
				if (key.valueType() == SettingValueType.INTEGER) {
					int max = maxIntValueFor(key);
					yield max == Integer.MAX_VALUE
						? "Giá trị phải là số nguyên dương lớn hơn 0."
						: "Giá trị phải là số nguyên trong khoảng từ 1 đến " + max + ".";
				}
				if (key.valueType() == SettingValueType.BOOLEAN) {
					yield "Giá trị phải là true hoặc false.";
				}
				yield "Giá trị cấu hình không hợp lệ.";
			}
		};
	}

	private void validateCrossKeyInvariantsForUpdate(Map<SettingKey, String> effectiveValues) {
		Set<LocalDate> holidays = Set.copyOf(getHolidays(effectiveValues));
		for (LocalDate workday : getCompensatoryWorkdays(effectiveValues)) {
			if (holidays.contains(workday)) {
				throw validationFailed(
					"Ngày " + workday + " không được trùng giữa ngày nghỉ lễ và ngày làm bù."
				);
			}
		}
	}

	private static BusinessException validationFailed(String message) {
		return new BusinessException(
			ApiErrorCode.VALIDATION_FAILED,
			ApiErrorMessages.VALIDATION_FAILED,
			List.of(new ApiErrorField("value", message))
		);
	}

	private static String parseBoolean(SettingKey key, String value) {
		String trimmed = value.trim();
		if ("true".equalsIgnoreCase(trimmed)) {
			return "true";
		}
		if ("false".equalsIgnoreCase(trimmed)) {
			return "false";
		}
		throw new IllegalStateException(
			"Invalid boolean value for setting '" + key.key() + "': " + value
		);
	}

	private static String parseNonBlankText(SettingKey key, String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("Setting '" + key.key() + "' must not be blank");
		}
		return value.trim();
	}

	static int resolveMaxUploadSizeMb(DataSize maxFileSize, DataSize maxRequestSize) {
		long effectiveBytes = Long.MAX_VALUE;
		if (maxFileSize != null && maxFileSize.toBytes() >= 0) {
			effectiveBytes = Math.min(effectiveBytes, maxFileSize.toBytes());
		}
		if (maxRequestSize != null && maxRequestSize.toBytes() >= 0) {
			effectiveBytes = Math.min(effectiveBytes, maxRequestSize.toBytes());
		}
		if (effectiveBytes == Long.MAX_VALUE) {
			return DEFAULT_MAX_UPLOAD_SIZE_MB;
		}
		long limitMb = effectiveBytes / BYTES_PER_MIB;
		if (limitMb <= 0) {
			throw new IllegalStateException(
				"Configured multipart limit must be at least 1MB, got " + effectiveBytes + " bytes"
			);
		}
		return (int) Math.min(limitMb, Integer.MAX_VALUE);
	}

	private int maxIntValueFor(SettingKey key) {
		if (key == SettingKey.MAX_UPLOAD_SIZE_MB) {
			return maxUploadSizeMb;
		}
		return MAX_INT_VALUES.getOrDefault(key, Integer.MAX_VALUE);
	}

	private int parsePositiveInt(SettingKey key, String value) {
		try {
			int parsed = Integer.parseInt(value.trim());
			int max = maxIntValueFor(key);
			if (parsed <= 0 || parsed > max) {
				throw new IllegalStateException(
					"Setting '" + key.key() + "' must be between 1 and " + max + ", got: " + value
				);
			}
			return parsed;
		}
		catch (NumberFormatException ex) {
			throw new IllegalStateException(
				"Invalid integer value for setting '" + key.key() + "': " + value,
				ex
			);
		}
	}

	private static void parseTime(SettingKey key, String value) {
		String trimmed = value.trim();
		if (trimmed.length() != 5) {
			throw new IllegalStateException(
				"Invalid HH:mm time value for setting '" + key.key() + "': " + value
			);
		}
		try {
			LocalTime.parse(trimmed, HH_MM_FORMATTER);
		}
		catch (RuntimeException ex) {
			throw new IllegalStateException(
				"Invalid HH:mm time value for setting '" + key.key() + "': " + value,
				ex
			);
		}
	}

	private List<LocalDate> parseDateArray(SettingKey key, String rawJson) {
		if (rawJson == null || rawJson.isBlank()) {
			throw new IllegalStateException("Setting '" + key.key() + "' must be a JSON array of ISO dates");
		}
		List<String> rawDates;
		try {
			rawDates = jsonMapper.readValue(rawJson, new TypeReference<List<String>>() {
			});
		}
		catch (RuntimeException ex) {
			throw new IllegalStateException(
				"Invalid JSON date array for setting '" + key.key() + "': " + rawJson,
				ex
			);
		}
		if (rawDates == null) {
			throw new IllegalStateException("Setting '" + key.key() + "' must not deserialize to null");
		}
		List<LocalDate> parsed = new ArrayList<>(rawDates.size());
		for (String rawDate : rawDates) {
			if (rawDate == null) {
				throw new IllegalStateException("Setting '" + key.key() + "' must not contain null date entries");
			}
			try {
				parsed.add(LocalDate.parse(rawDate));
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException(
					"Invalid ISO date '" + rawDate + "' in setting '" + key.key() + "'",
					ex
				);
			}
		}
		return List.copyOf(parsed);
	}

	private void validateCrossKeyInvariants(Map<SettingKey, String> effectiveValues) {
		if (effectiveValues.containsKey(SettingKey.HOLIDAYS)
			&& effectiveValues.containsKey(SettingKey.COMPENSATORY_WORKDAYS)) {
			Set<LocalDate> holidays = Set.copyOf(getHolidays(effectiveValues));
			for (LocalDate workday : getCompensatoryWorkdays(effectiveValues)) {
				if (holidays.contains(workday)) {
					throw new IllegalStateException(
						"Date " + workday + " cannot appear in both '" + SettingKey.HOLIDAYS.key()
							+ "' and '" + SettingKey.COMPENSATORY_WORKDAYS.key() + "'"
					);
				}
			}
		}
	}

	private List<SeedEntry> loadSeedEntries() {
		ClassPathResource resource = new ClassPathResource(DEFAULT_SEED_RESOURCE);
		try (InputStream in = resource.getInputStream()) {
			return jsonMapper.readValue(in, new TypeReference<List<SeedEntry>>() {
			});
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to load seed settings from " + DEFAULT_SEED_RESOURCE, ex);
		}
	}

	private record SeedEntry(String key, SettingValueType valueType, String value) {
	}
}
