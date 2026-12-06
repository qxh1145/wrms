package com.cfrms.api.core.settings;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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
	private static final DateTimeFormatter STRICT_TIME_FORMATTER =
		DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

	private final SettingRepository settingRepository;
	private final HistoryService historyService;
	private final JsonMapper jsonMapper;
	private final Clock clock;

	public SettingsService(
			SettingRepository settingRepository,
			HistoryService historyService,
			JsonMapper jsonMapper,
			Clock clock) {
		this.settingRepository = settingRepository;
		this.historyService = historyService;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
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
		Set<String> seedKeys = new HashSet<>(defaults.size());
		for (SeedEntry entry : defaults) {
			if (entry == null || entry.key() == null) {
				throw new IllegalStateException("Malformed entry in seed file: " + DEFAULT_SEED_RESOURCE);
			}
			if (!seedKeys.add(entry.key())) {
				throw new IllegalStateException("Duplicate setting key in seed file: " + entry.key());
			}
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

		for (SettingKey requiredKey : SettingKey.values()) {
			if (!effectiveValues.containsKey(requiredKey)) {
				throw new IllegalStateException(
					"Missing required setting '" + requiredKey.key() + "' in both database and seed file"
				);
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

	public String getString(SettingKey key) {
		Objects.requireNonNull(key, "key");
		return settingRepository.findById(key.key())
			.map(SettingEntity::getValue)
			.orElseThrow(() -> new IllegalStateException("Missing required setting in database: " + key.key()));
	}

	public int getInt(SettingKey key) {
		return Integer.parseInt(getString(key).trim());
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
		switch (key) {
			case MIN_MOBILE_APP_VERSION -> SemverVersion.parse(value)
				.orElseThrow(() -> new IllegalStateException(
					"Invalid semver value for setting '" + key.key() + "': " + value
				));
			case DEFAULT_PROCESSING_WORKING_DAYS,
				DUPLICATE_RADIUS_METERS,
				MAX_PHOTOS_PER_REPORT,
				MAX_UPLOAD_SIZE_MB,
				RETENTION_YEARS -> parsePositiveInt(key, value);
			case NIGHT_WINDOW_START, NIGHT_WINDOW_END -> parseTime(key, value);
			case HOLIDAYS, COMPENSATORY_WORKDAYS -> parseDateArray(key, value);
		}
	}

	private static void parsePositiveInt(SettingKey key, String value) {
		try {
			int parsed = Integer.parseInt(value.trim());
			if (parsed <= 0) {
				throw new IllegalStateException(
					"Setting '" + key.key() + "' must be a positive integer, got: " + value
				);
			}
		}
		catch (NumberFormatException ex) {
			throw new IllegalStateException(
				"Invalid integer value for setting '" + key.key() + "': " + value,
				ex
			);
		}
	}

	private static void parseTime(SettingKey key, String value) {
		try {
			LocalTime.parse(value.trim(), STRICT_TIME_FORMATTER);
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
		Set<LocalDate> seen = new HashSet<>(rawDates.size());
		for (String rawDate : rawDates) {
			if (rawDate == null) {
				throw new IllegalStateException("Setting '" + key.key() + "' must not contain null date entries");
			}
			LocalDate date;
			try {
				date = LocalDate.parse(rawDate);
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException(
					"Invalid ISO date '" + rawDate + "' in setting '" + key.key() + "'",
					ex
				);
			}
			if (!seen.add(date)) {
				throw new IllegalStateException(
					"Duplicate ISO date '" + date + "' in setting '" + key.key() + "'"
				);
			}
			parsed.add(date);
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
			List<SeedEntry> entries = jsonMapper.readValue(in, new TypeReference<List<SeedEntry>>() {
			});
			if (entries == null) {
				throw new IllegalStateException("Seed settings file must not be null: " + DEFAULT_SEED_RESOURCE);
			}
			return entries;
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to load seed settings from " + DEFAULT_SEED_RESOURCE, ex);
		}
	}

	private record SeedEntry(String key, SettingValueType valueType, String value) {
	}
}
