package com.health.util;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * "Today" for the user making the request. The server runs in UTC, so LocalDate.now()
 * is the wrong day for anyone far from UTC around midnight (e.g. IST between 00:00
 * and 05:30). The frontend sends its IANA zone (e.g. "Asia/Kolkata") in X-Timezone.
 */
public final class UserClock {

	public static final String TIMEZONE_HEADER = "X-Timezone";

	private UserClock() {
	}

	public static ZoneId userZone() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
			String tz = attrs.getRequest().getHeader(TIMEZONE_HEADER);
			if (tz != null && !tz.isBlank()) {
				try {
					return ZoneId.of(tz.trim());
				} catch (DateTimeException ignored) {
					// Unknown zone: fall back to the server's.
				}
			}
		}
		return ZoneId.systemDefault();
	}

	public static LocalDate today() {
		return LocalDate.now(userZone());
	}

	/** The client's date (yyyy-MM-dd) if it sent one, else the user's today. */
	public static LocalDate dateOrToday(String date) {
		if (date == null || date.isBlank()) {
			return today();
		}
		try {
			return LocalDate.parse(date.trim().substring(0, Math.min(10, date.trim().length())));
		} catch (DateTimeException e) {
			throw new IllegalArgumentException("Invalid date: " + date);
		}
	}
}
