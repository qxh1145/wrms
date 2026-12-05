package com.cfrms.api.core.settings;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.LocalDate;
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
 * Runtime settings loader, startup seed synchronizer, and typed accessor (AD-16).
 */
@Service
public class SettingsService {

	private static final String DEFAULT_SEED_RESOURCE = "config/seed/settings-default.json";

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
		Set<String> existingKeys = new HashSet<>(existing.size());
		for (SettingEntity entity : existing) {
			String key = entity.getKey();
			if (SettingKey.fromKey(key).isEmpty()) {
				throw new IllegalStateException("Unknown setting key found in database: " + key);
			}
			existingKeys.add(key);
		}

		List<SeedEntry> defaults = loadSeedEntries();
		List<SettingEntity> missingEntities = new ArrayList<>();
		for (SeedEntry entry : defaults) {
			SettingKey settingKey = SettingKey.fromKey(entry.key())
				.orElseThrow(() -> new IllegalStateException("Unknown setting key in seed file: " + entry.key()));
			if (settingKey.valueType() != entry.valueType()) {
				throw new IllegalStateException("Mismatched valueType for seed setting key: " + entry.key());
			}
			if (!existingKeys.contains(entry.key())) {
				missingEntities.add(new SettingEntity(
					entry.key(),
					entry.value(),
					entry.valueType(),
					clock.instant()
				));
			}
		}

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
		return Integer.parseInt(getString(key));
	}

	public List<LocalDate> getHolidays(Map<SettingKey, String> snapshot) {
		String rawJson = snapshot.get(SettingKey.HOLIDAYS);
		if (rawJson == null || rawJson.isBlank()) {
			return List.of();
		}
		List<String> rawDates = jsonMapper.readValue(rawJson, new TypeReference<List<String>>() {
		});
		return rawDates.stream().map(LocalDate::parse).toList();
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
