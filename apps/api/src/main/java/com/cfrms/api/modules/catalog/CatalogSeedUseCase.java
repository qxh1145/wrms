package com.cfrms.api.modules.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;

import tools.jackson.databind.json.JsonMapper;

/**
 * Seeds missing default domains, categories, and processing units on startup without
 * overwriting existing or hidden rows, validates {@code cfrms.catalog.pilot-domain-code},
 * and serves active resident categories (Story 1.1 / AD-8, AD-16).
 */
@Service
public class CatalogSeedUseCase {

	private static final String DEFAULT_CATALOG_SEED_RESOURCE = "config/seed/catalog-default.json";

	private final DomainRepository domainRepository;
	private final CategoryRepository categoryRepository;
	private final UnitRepository unitRepository;
	private final HistoryService historyService;
	private final CatalogProperties catalogProperties;
	private final JsonMapper jsonMapper;
	private final Clock clock;

	CatalogSeedUseCase(
			DomainRepository domainRepository,
			CategoryRepository categoryRepository,
			UnitRepository unitRepository,
			HistoryService historyService,
			CatalogProperties catalogProperties,
			JsonMapper jsonMapper,
			Clock clock) {
		this.domainRepository = domainRepository;
		this.categoryRepository = categoryRepository;
		this.unitRepository = unitRepository;
		this.historyService = historyService;
		this.catalogProperties = catalogProperties;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
	}

	@Transactional
	public int synchronizeAndVerifyAtStartup() {
		CatalogSeedDocument seed = loadSeedDocument();
		validateSeedDocument(seed);

		Instant now = clock.instant();
		int insertedCount = 0;

		Map<String, DomainEntity> domainsByCode = new HashMap<>();
		for (DomainEntity existing : domainRepository.findAll()) {
			domainsByCode.put(existing.getCode(), existing);
		}
		List<DomainEntity> newDomains = new ArrayList<>();
		for (DomainSeed entry : seed.domains()) {
			if (!domainsByCode.containsKey(entry.code())) {
				DomainEntity entity = new DomainEntity(UUID.randomUUID(), entry.code(), entry.name(), now);
				newDomains.add(entity);
				domainsByCode.put(entity.getCode(), entity);
			}
		}
		if (!newDomains.isEmpty()) {
			domainRepository.saveAll(newDomains);
			insertedCount += newDomains.size();
		}

		Set<String> existingCategoryCodes = new HashSet<>();
		for (CategoryEntity existing : categoryRepository.findAll()) {
			existingCategoryCodes.add(existing.getCode());
		}
		List<CategoryEntity> newCategories = new ArrayList<>();
		for (CategorySeed entry : seed.categories()) {
			if (!existingCategoryCodes.contains(entry.code())) {
				DomainEntity domain = domainsByCode.get(entry.domainCode());
				if (domain == null) {
					throw new IllegalStateException(
						"Category seed '" + entry.code() + "' references unknown domainCode '" + entry.domainCode() + "'"
					);
				}
				newCategories.add(new CategoryEntity(UUID.randomUUID(), domain.getId(), entry.code(), entry.name(), now));
				existingCategoryCodes.add(entry.code());
			}
		}
		if (!newCategories.isEmpty()) {
			categoryRepository.saveAll(newCategories);
			insertedCount += newCategories.size();
		}

		Set<String> existingUnitCodes = new HashSet<>();
		for (UnitEntity existing : unitRepository.findAll()) {
			existingUnitCodes.add(existing.getCode());
		}
		List<UnitEntity> newUnits = new ArrayList<>();
		for (UnitSeed entry : seed.units()) {
			if (!existingUnitCodes.contains(entry.code())) {
				newUnits.add(new UnitEntity(
					UUID.randomUUID(),
					entry.code(),
					entry.name(),
					entry.unitType(),
					entry.mode(),
					now
				));
				existingUnitCodes.add(entry.code());
			}
		}
		if (!newUnits.isEmpty()) {
			unitRepository.saveAll(newUnits);
			insertedCount += newUnits.size();
		}

		String pilotCode = catalogProperties.pilotDomainCode();
		if (pilotCode.isBlank() || !domainsByCode.containsKey(pilotCode)) {
			throw new IllegalStateException(
				"Invalid or missing deployment config 'cfrms.catalog.pilot-domain-code' (CFRMS_PILOT_DOMAIN_CODE): '"
					+ pilotCode + "' does not match any domain in database"
			);
		}

		if (insertedCount > 0) {
			historyService.recordConfig(
				HistoryActor.system(),
				new HistoryEventPayload.ConfigSeededPayload(insertedCount)
			);
		}
		return insertedCount;
	}

	@Transactional(readOnly = true)
	public ResidentCategoriesResponse getResidentCategories() {
		List<DomainEntity> activeDomains = domainRepository.findAllByHiddenAtIsNullOrderByCodeAsc();
		List<CategoryEntity> activeCategories = categoryRepository.findAllByHiddenAtIsNullOrderByCodeAsc();

		Map<UUID, List<ResidentCategoryItem>> categoriesByDomainId = new HashMap<>();
		for (CategoryEntity category : activeCategories) {
			categoriesByDomainId
				.computeIfAbsent(category.getDomainId(), ignored -> new ArrayList<>())
				.add(new ResidentCategoryItem(category.getId(), category.getCode(), category.getName()));
		}

		String pilotCode = catalogProperties.pilotDomainCode();
		List<ResidentDomainItem> domainItems = activeDomains.stream()
			.map(domain -> new ResidentDomainItem(
				domain.getId(),
				domain.getCode(),
				domain.getName(),
				domain.getCode().equals(pilotCode),
				List.copyOf(categoriesByDomainId.getOrDefault(domain.getId(), List.of()))
			))
			.toList();

		return new ResidentCategoriesResponse(domainItems);
	}

	private CatalogSeedDocument loadSeedDocument() {
		ClassPathResource resource = new ClassPathResource(DEFAULT_CATALOG_SEED_RESOURCE);
		try (InputStream in = resource.getInputStream()) {
			CatalogSeedDocument doc = jsonMapper.readValue(in, CatalogSeedDocument.class);
			if (doc == null) {
				throw new IllegalStateException("Catalog seed file must not be null: " + DEFAULT_CATALOG_SEED_RESOURCE);
			}
			return doc;
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to load catalog seed from " + DEFAULT_CATALOG_SEED_RESOURCE, ex);
		}
	}

	private static void validateSeedDocument(CatalogSeedDocument seed) {
		if (seed.domains() == null || seed.domains().isEmpty()) {
			throw new IllegalStateException("Catalog seed must contain domains");
		}
		if (seed.categories() == null || seed.categories().isEmpty()) {
			throw new IllegalStateException("Catalog seed must contain categories");
		}
		if (seed.units() == null || seed.units().isEmpty()) {
			throw new IllegalStateException("Catalog seed must contain units");
		}
		Set<String> domainCodes = new HashSet<>();
		for (DomainSeed d : seed.domains()) {
			if (d == null || isBlank(d.code()) || isBlank(d.name()) || !d.code().equals(d.code().trim())) {
				throw new IllegalStateException("Malformed domain entry in catalog seed");
			}
			if (!domainCodes.add(d.code())) {
				throw new IllegalStateException("Duplicate domain code in catalog seed: " + d.code());
			}
		}
		Set<String> categoryCodes = new HashSet<>();
		for (CategorySeed c : seed.categories()) {
			if (c == null || isBlank(c.code()) || isBlank(c.domainCode()) || isBlank(c.name())
				|| !c.code().equals(c.code().trim())) {
				throw new IllegalStateException("Malformed category entry in catalog seed");
			}
			if (!domainCodes.contains(c.domainCode())) {
				throw new IllegalStateException(
					"Category seed '" + c.code() + "' references unknown domainCode '" + c.domainCode() + "'"
				);
			}
			if (!categoryCodes.add(c.code())) {
				throw new IllegalStateException("Duplicate category code in catalog seed: " + c.code());
			}
		}
		Set<String> unitCodes = new HashSet<>();
		for (UnitSeed u : seed.units()) {
			if (u == null || isBlank(u.code()) || isBlank(u.name()) || u.unitType() == null || u.mode() == null
				|| !u.code().equals(u.code().trim())) {
				throw new IllegalStateException("Malformed unit entry in catalog seed");
			}
			if (!unitCodes.add(u.code())) {
				throw new IllegalStateException("Duplicate unit code in catalog seed: " + u.code());
			}
		}
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private record CatalogSeedDocument(
		List<DomainSeed> domains,
		List<CategorySeed> categories,
		List<UnitSeed> units) {
	}

	private record DomainSeed(String code, String name) {
	}

	private record CategorySeed(String code, String domainCode, String name) {
	}

	private record UnitSeed(String code, String name, UnitType unitType, UnitMode mode) {
	}
}
