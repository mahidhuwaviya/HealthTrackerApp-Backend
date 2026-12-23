package com.health.util;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * "Today" for the user making the request. The server runs in UTC, so LocalDate.now()
 * is the wrong day for anyone far from UTC around midnight (e.g. IST between 00:00
 * and 05:30). The frontend sends its IANA zone (e.g. "Asia/Kolkata") in X-Timezone.
 */
public final class UserClock {

	public static final String TIMEZONE_HEADER = "X-Timezone";

	/** The earliest time zone on Earth: once a date has started anywhere, it is not "the future". */
	private static final ZoneOffset EARLIEST_ZONE = ZoneOffset.ofHours(14);

	private UserClock() {
	}

	/** The zone from the X-Timezone header, if the request sent a valid one. */
	static Optional<ZoneId> zoneFromHeader() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
			String tz = attrs.getRequest().getHeader(TIMEZONE_HEADER);
			if (tz != null && !tz.isBlank()) {
				try {
					return Optional.of(ZoneId.of(tz.trim()));
				} catch (DateTimeException ignored) {
					// Unknown zone: treat it as missing.
				}
			}
		}
		return Optional.empty();
	}

	public static ZoneId userZone() {
		return zoneFromHeader().orElse(ZoneId.systemDefault());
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

	/**
	 * The date to log an entry on: like {@link #dateOrToday}, but a day that hasn't
	 * started yet for the user is rejected, so meals, water, steps and workouts can't
	 * be logged in the future.
	 *
	 * Without a valid X-Timezone header the user's day is unknown, so the check only
	 * rejects dates that haven't started anywhere on Earth yet.
	 */
	public static LocalDate loggableDate(String date) {
		LocalDate day = dateOrToday(date);
		LocalDate latest = zoneFromHeader()
				.map(LocalDate::now)
				.orElseGet(() -> LocalDate.now(EARLIEST_ZONE));
		if (day.isAfter(latest)) {
			throw new IllegalArgumentException("Date can't be in the future");
		}
		return day;
	}
}
