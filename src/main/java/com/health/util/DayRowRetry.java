package com.health.util;

import org.springframework.dao.DataIntegrityViolationException;

/**
 * Meals, workouts and steps each keep one row per user per day, enforced by a
 * unique (profile_id, log_date) constraint. Logging finds that day's row or
 * creates it, so two requests at the same moment for a day with no row yet both
 * create one, and the second insert fails on the constraint.
 *
 * Retrying once fixes it: by then the other request's row exists, so the retry
 * finds it and adds to it. The action must run in its own transaction (call the
 * DAO through its Spring proxy), so the failed attempt is fully rolled back.
 */
public final class DayRowRetry {

	@FunctionalInterface
	public interface Action<T> {
		T run() throws Exception;
	}

	private DayRowRetry() {
	}

	public static <T> T retryOnceIfDayCreatedConcurrently(Action<T> action) throws Exception {
		try {
			return action.run();
		} catch (DataIntegrityViolationException e) {
			return action.run();
		}
	}
}
