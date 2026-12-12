package com.cfrms.api.modules.catalog;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Queries active {@code IN_SYSTEM} processing units for admin account creation and editing (Story 1.4).
 */
@Service
public class AdminUnitsQueryUseCase {

	private final UnitRepository unitRepository;

	AdminUnitsQueryUseCase(UnitRepository unitRepository) {
		this.unitRepository = unitRepository;
	}

	@Transactional(readOnly = true)
	public AdminUnitsResponse listActiveInSystemUnits() {
		List<AdminUnitOptionResponse> items = unitRepository
			.findAllByHiddenAtIsNullAndModeOrderByNameAsc(UnitMode.IN_SYSTEM)
			.stream()
			.map(unit -> new AdminUnitOptionResponse(
				unit.getId(),
				unit.getCode(),
				unit.getName(),
				unit.getUnitType(),
				unit.getMode()
			))
			.toList();
		return new AdminUnitsResponse(items);
	}
}
