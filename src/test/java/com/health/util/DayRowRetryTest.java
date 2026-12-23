package com.health.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class DayRowRetryTest {

	@Test
	void successRunsOnce() throws Exception {
		AtomicInteger calls = new AtomicInteger();

		Boolean result = DayRowRetry.retryOnceIfDayCreatedConcurrently(() -> {
			calls.incrementAndGet();
			return true;
		});

		assertEquals(true, result);
		assertEquals(1, calls.get());
	}

	@Test
	void duplicateDayIsRetriedOnce() throws Exception {
		AtomicInteger calls = new AtomicInteger();

		Boolean result = DayRowRetry.retryOnceIfDayCreatedConcurrently(() -> {
			if (calls.incrementAndGet() == 1) {
				throw new DataIntegrityViolationException("uk_daily_meal_logs_profile_day");
			}
			return true;
		});

		assertEquals(true, result);
		assertEquals(2, calls.get());
	}

	@Test
	void secondFailureIsNotSwallowed() {
		AtomicInteger calls = new AtomicInteger();

		assertThrows(DataIntegrityViolationException.class, () -> DayRowRetry.retryOnceIfDayCreatedConcurrently(() -> {
			calls.incrementAndGet();
			throw new DataIntegrityViolationException("still failing");
		}));
		assertEquals(2, calls.get());
	}

	@Test
	void otherErrorsAreNotRetried() {
		AtomicInteger calls = new AtomicInteger();

		assertThrows(IllegalArgumentException.class, () -> DayRowRetry.retryOnceIfDayCreatedConcurrently(() -> {
			calls.incrementAndGet();
			throw new IllegalArgumentException("Date can't be in the future");
		}));
		assertEquals(1, calls.get());
	}
}
