package com.cfrms.api.core.calendar;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

/**
 * Working-day arithmetic evaluated exclusively in {@code Asia/Ho_Chi_Minh} (AD-27 rule 9),
 * skipping configured holidays and weekends unless explicitly marked as compensatory workdays.
 */
@Component
public class WorkingDayCalendar {

	public static final ZoneId WARD_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

	public String zoneId() {
		return WARD_ZONE.getId();
	}

	public boolean isWorkingDay(LocalDate date, Set<LocalDate> holidays) {
		return isWorkingDay(date, holidays, Set.of());
	}

	public boolean isWorkingDay(LocalDate date, Set<LocalDate> holidays, Set<LocalDate> compensatoryWorkdays) {
		Objects.requireNonNull(date, "date");
		if (holidays != null && holidays.contains(date)) {
			return false;
		}
		if (compensatoryWorkdays != null && compensatoryWorkdays.contains(date)) {
			return true;
		}
		DayOfWeek day = date.getDayOfWeek();
		return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
	}

	public LocalDate addWorkingDays(LocalDate startDate, int workingDays, Set<LocalDate> holidays) {
		return addWorkingDays(startDate, workingDays, holidays, Set.of());
	}

	public LocalDate addWorkingDays(
			LocalDate startDate,
			int workingDays,
			Set<LocalDate> holidays,
			Set<LocalDate> compensatoryWorkdays) {
		Objects.requireNonNull(startDate, "startDate");
		if (workingDays < 0) {
			throw new IllegalArgumentException("workingDays must not be negative: " + workingDays);
		}
		Set<LocalDate> safeHolidays = holidays == null ? Set.of() : holidays;
		Set<LocalDate> safeCompensatory = compensatoryWorkdays == null ? Set.of() : compensatoryWorkdays;
		LocalDate current = startDate;
		int remaining = workingDays;
		while (remaining > 0) {
			current = current.plusDays(1);
			if (isWorkingDay(current, safeHolidays, safeCompensatory)) {
				remaining--;
			}
		}
		return current;
	}

	public Instant addWorkingDays(Instant startInstant, int workingDays, Set<LocalDate> holidays) {
		return addWorkingDays(startInstant, workingDays, holidays, Set.of());
	}

	public Instant addWorkingDays(
			Instant startInstant,
			int workingDays,
			Set<LocalDate> holidays,
			Set<LocalDate> compensatoryWorkdays) {
		Objects.requireNonNull(startInstant, "startInstant");
		ZonedDateTime startInWard = startInstant.atZone(WARD_ZONE);
		LocalDate targetDate = addWorkingDays(startInWard.toLocalDate(), workingDays, holidays, compensatoryWorkdays);
		return ZonedDateTime.of(targetDate, startInWard.toLocalTime(), WARD_ZONE).toInstant();
	}
}
