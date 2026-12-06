package com.cfrms.api.core.calendar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.io.ClassPathResource;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class WorkingDayCalendarTest {

	private static final SeedCalendar SEED_CALENDAR = loadSeedCalendar();

	private final WorkingDayCalendar calendar = new WorkingDayCalendar();

	@ParameterizedTest(name = "{0} + {1} working days (holidays={2}, comp={3}) -> {4}")
	@MethodSource("workingDayCases")
	void addsWorkingDaysInWardTimezoneSkippingWeekendsAndHolidays(
			LocalDate startDate,
			int workingDays,
			Set<LocalDate> holidays,
			Set<LocalDate> compensatoryWorkdays,
			LocalDate expectedDate) {
		assertThat(calendar.addWorkingDays(startDate, workingDays, holidays, compensatoryWorkdays))
			.isEqualTo(expectedDate);
	}

	static Stream<Arguments> workingDayCases() {
		Set<LocalDate> holidays = SEED_CALENDAR.holidays();
		Set<LocalDate> comp = SEED_CALENDAR.compensatoryWorkdays();
		return Stream.of(
			// Zero working days stays on the start date
			Arguments.of(LocalDate.of(2026, 4, 27), 0, holidays, comp, LocalDate.of(2026, 4, 27)),
			// Plain Monday + 10 working days = +14 calendar days (skips 2 weekends)
			Arguments.of(LocalDate.of(2026, 12, 7), 10, holidays, comp, LocalDate.of(2026, 12, 21)),
			// Friday + 1 working day skips Saturday & Sunday -> Monday
			Arguments.of(LocalDate.of(2026, 12, 4), 1, holidays, comp, LocalDate.of(2026, 12, 7)),
			// 2026 Tet Nguyen Dan (2026-02-16..20 + weekends): Fri 2026-02-13 + 10 working days -> Fri 2026-03-06
			Arguments.of(LocalDate.of(2026, 2, 13), 10, holidays, comp, LocalDate.of(2026, 3, 6)),
			// 2026 Hung Kings' Day (Sun 2026-04-26, observed Mon 2026-04-27): Fri 2026-04-24 + 1 working day -> Tue 2026-04-28
			Arguments.of(LocalDate.of(2026, 4, 24), 1, holidays, comp, LocalDate.of(2026, 4, 28)),
			// 2026 Apr 30 - May 1: Wed 2026-04-29 + 10 working days -> Fri 2026-05-15
			Arguments.of(LocalDate.of(2026, 4, 29), 10, holidays, comp, LocalDate.of(2026, 5, 15)),
			// 2026 National Day with Saturday makeup workday 2026-08-22 + Aug 31..Sep 2 off:
			// Fri 2026-08-21 + 10 working days counts Sat 2026-08-22 (1), Mon..Fri Aug 24..28 (5 -> 6),
			// skips Sat 29/Sun 30/Mon 31/Tue 1/Wed 2, counts Thu 3/Fri 4 (2 -> 8), Mon 7/Tue 8 (2 -> 10) -> Tue 2026-09-08
			Arguments.of(LocalDate.of(2026, 8, 21), 10, holidays, comp, LocalDate.of(2026, 9, 8)),
			// 2027 Tet Nguyen Dan (2027-02-04..2027-02-10): Wed 2027-02-03 + 10 working days -> Wed 2027-02-24
			Arguments.of(LocalDate.of(2027, 2, 3), 10, holidays, comp, LocalDate.of(2027, 2, 24)),
			// 2027 National Day 2/9-3/9: Wed 2027-09-01 + 10 working days -> Fri 2027-09-17
			Arguments.of(LocalDate.of(2027, 9, 1), 10, holidays, comp, LocalDate.of(2027, 9, 17)),
			// Starting on a holiday itself + 10 working days skips adjacent holidays & weekends
			Arguments.of(LocalDate.of(2026, 4, 30), 10, holidays, comp, LocalDate.of(2026, 5, 15))
		);
	}

	@Test
	void evaluatesInstantInAsiaHoChiMinhTimezoneAcrossUtcMidnightBoundary() {
		// 2026-04-29T17:30:00Z is 2026-04-30T00:30:00+07:00 (already April 30 in Vietnam)
		Instant wardMorningApr30 = Instant.parse("2026-04-29T17:30:00Z");

		Instant target = calendar.addWorkingDays(
			wardMorningApr30,
			1,
			SEED_CALENDAR.holidays(),
			SEED_CALENDAR.compensatoryWorkdays()
		);

		// Skips Thu 30/4, Fri 1/5, Sat 2/5, Sun 3/5 -> Mon 2026-05-04 00:30+07:00
		assertThat(target).isEqualTo(Instant.parse("2026-05-03T17:30:00Z"));
	}

	@Test
	void saturdayCompensatoryWorkdayIsTreatedAsWorkingDayUnlikeRegularSaturday() {
		assertThat(calendar.isWorkingDay(
			LocalDate.of(2026, 8, 22),
			SEED_CALENDAR.holidays(),
			SEED_CALENDAR.compensatoryWorkdays()
		)).isTrue();
		assertThat(calendar.isWorkingDay(
			LocalDate.of(2026, 8, 29),
			SEED_CALENDAR.holidays(),
			SEED_CALENDAR.compensatoryWorkdays()
		)).isFalse();
	}

	@Test
	void rejectsNegativeWorkingDays() {
		assertThatThrownBy(() -> calendar.addWorkingDays(LocalDate.of(2026, 12, 7), -1, Set.of()))
			.isInstanceOf(IllegalArgumentException.class);
	}

	private static SeedCalendar loadSeedCalendar() {
		JsonMapper mapper = JsonMapper.builder().build();
		try (InputStream in = new ClassPathResource("config/seed/settings-default.json").getInputStream()) {
			List<Map<String, String>> entries = mapper.readValue(in, new TypeReference<>() {
			});
			Map<String, String> byKey = entries.stream()
				.collect(Collectors.toMap(e -> e.get("key"), e -> e.get("value")));
			Set<LocalDate> holidays = parseDateSet(mapper, byKey.get("holidays"));
			Set<LocalDate> compensatory = parseDateSet(mapper, byKey.get("compensatory_workdays"));
			return new SeedCalendar(holidays, compensatory);
		}
		catch (Exception ex) {
			throw new IllegalStateException("Failed to load seed calendar for test", ex);
		}
	}

	private static Set<LocalDate> parseDateSet(JsonMapper mapper, String rawJson) {
		List<String> dates = mapper.readValue(rawJson, new TypeReference<>() {
		});
		return dates.stream().map(LocalDate::parse).collect(Collectors.toUnmodifiableSet());
	}

	private record SeedCalendar(Set<LocalDate> holidays, Set<LocalDate> compensatoryWorkdays) {
	}
}
