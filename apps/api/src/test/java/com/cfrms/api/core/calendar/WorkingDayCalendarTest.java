package com.cfrms.api.core.calendar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WorkingDayCalendarTest {

	private final WorkingDayCalendar calendar = new WorkingDayCalendar();

	@ParameterizedTest(name = "{0} + {1} working days (holidays={2}) -> {3}")
	@MethodSource("workingDayCases")
	void addsWorkingDaysInWardTimezoneSkippingWeekendsAndHolidays(
			LocalDate startDate,
			int workingDays,
			Set<LocalDate> holidays,
			LocalDate expectedDate) {
		assertThat(calendar.addWorkingDays(startDate, workingDays, holidays)).isEqualTo(expectedDate);
	}

	static Stream<Arguments> workingDayCases() {
		Set<LocalDate> vietnamAprilMayHolidays = Set.of(
			LocalDate.of(2026, 4, 30),
			LocalDate.of(2026, 5, 1)
		);
		Set<LocalDate> nationalDayAndAdjacent = Set.of(
			LocalDate.of(2026, 9, 2),
			LocalDate.of(2026, 9, 3)
		);
		return Stream.of(
			// Zero working days stays on the start date
			Arguments.of(LocalDate.of(2026, 4, 27), 0, Set.of(), LocalDate.of(2026, 4, 27)),
			// Plain Monday + 10 working days = +14 calendar days (skips 2 weekends)
			Arguments.of(LocalDate.of(2026, 12, 7), 10, Set.of(), LocalDate.of(2026, 12, 21)),
			// Friday + 1 working day skips Saturday & Sunday -> Monday
			Arguments.of(LocalDate.of(2026, 12, 4), 1, Set.of(), LocalDate.of(2026, 12, 7)),
			// Saturday + 1 working day -> Monday
			Arguments.of(LocalDate.of(2026, 12, 5), 1, Set.of(), LocalDate.of(2026, 12, 7)),
			// Sunday + 10 working days -> Monday..Friday (5) + Mon..Friday (5) = second Friday
			Arguments.of(LocalDate.of(2026, 12, 6), 10, Set.of(), LocalDate.of(2026, 12, 18)),
			// Wed 2026-04-29 + 10 working days skips Thu 30/4, Fri 1/5, Sat 2/5, Sun 3/5 and 2 more weekends
			Arguments.of(LocalDate.of(2026, 4, 29), 10, vietnamAprilMayHolidays, LocalDate.of(2026, 5, 15)),
			// Mid-week multi-day holiday block + weekends: Tue 2026-09-01 + 10 working days
			Arguments.of(LocalDate.of(2026, 9, 1), 10, nationalDayAndAdjacent, LocalDate.of(2026, 9, 17)),
			// Starting on a holiday itself + 10 working days skips adjacent holiday and weekends
			Arguments.of(LocalDate.of(2026, 4, 30), 10, vietnamAprilMayHolidays, LocalDate.of(2026, 5, 15))
		);
	}

	@Test
	void evaluatesInstantInAsiaHoChiMinhTimezoneAcrossUtcMidnightBoundary() {
		// 2026-04-29T17:30:00Z is 2026-04-30T00:30:00+07:00 (already April 30 in Vietnam!)
		Instant wardMorningApr30 = Instant.parse("2026-04-29T17:30:00Z");
		Set<LocalDate> holidays = Set.of(LocalDate.of(2026, 4, 30), LocalDate.of(2026, 5, 1));

		Instant target = calendar.addWorkingDays(wardMorningApr30, 1, holidays);

		// Skips Thu 30/4 (holiday), Fri 1/5 (holiday), Sat 2/5, Sun 3/5 -> Mon 2026-05-04 00:30+07:00
		assertThat(target).isEqualTo(Instant.parse("2026-05-03T17:30:00Z"));
	}

	@Test
	void rejectsNegativeWorkingDays() {
		assertThatThrownBy(() -> calendar.addWorkingDays(LocalDate.of(2026, 12, 7), -1, Set.of()))
			.isInstanceOf(IllegalArgumentException.class);
	}
}
