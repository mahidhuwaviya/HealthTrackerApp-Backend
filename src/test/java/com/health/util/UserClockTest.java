package com.health.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class UserClockTest {

	private static final String ZONE = "Asia/Kolkata";

	private void requestWithTimezone(String tz) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		if (tz != null) {
			request.addHeader(UserClock.TIMEZONE_HEADER, tz);
		}
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
	}

	@AfterEach
	void clearRequest() {
		RequestContextHolder.resetRequestAttributes();
	}

	@Test
	void todayAndPastDatesCanBeLogged() {
		requestWithTimezone(ZONE);
		LocalDate today = LocalDate.now(ZoneId.of(ZONE));

		assertEquals(today, UserClock.loggableDate(today.toString()));
		assertEquals(today.minusDays(30), UserClock.loggableDate(today.minusDays(30).toString()));
	}

	@Test
	void missingDateMeansToday() {
		requestWithTimezone(ZONE);
		assertEquals(LocalDate.now(ZoneId.of(ZONE)), UserClock.loggableDate(null));
	}

	@Test
	void tomorrowIsRejected() {
		requestWithTimezone(ZONE);
		String tomorrow = LocalDate.now(ZoneId.of(ZONE)).plusDays(1).toString();

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> UserClock.loggableDate(tomorrow));
		assertEquals("Date can't be in the future", e.getMessage());
	}

	@Test
	void withoutTimezoneOnlyDatesThatHaveNotStartedAnywhereAreRejected() {
		requestWithTimezone(null);
		LocalDate earliestToday = LocalDate.now(ZoneOffset.ofHours(14));

		assertEquals(earliestToday, UserClock.loggableDate(earliestToday.toString()));
		assertThrows(IllegalArgumentException.class,
				() -> UserClock.loggableDate(earliestToday.plusDays(1).toString()));
	}

	@Test
	void invalidDateIsRejected() {
		requestWithTimezone(ZONE);
		assertThrows(IllegalArgumentException.class, () -> UserClock.loggableDate("not-a-date"));
	}
}
