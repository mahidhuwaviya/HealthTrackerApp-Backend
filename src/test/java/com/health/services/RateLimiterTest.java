package com.health.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class RateLimiterTest {

	/** A clock the test can move forward. */
	private static final class TestClock extends Clock {
		final AtomicLong millis = new AtomicLong(1_000_000);
		@Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
		@Override public Clock withZone(java.time.ZoneId zone) { return this; }
		@Override public Instant instant() { return Instant.ofEpochMilli(millis.get()); }
	}

	@Test
	void blocksAfterTheLimitAndRecoversAfterTheWindow() {
		TestClock clock = new TestClock();
		RateLimiter limiter = new RateLimiter(clock);

		for (int i = 0; i < 3; i++) {
			limiter.acquire("k", 3, Duration.ofMinutes(10), "slow down");
		}
		RateLimiter.TooManyRequestsException e = assertThrows(RateLimiter.TooManyRequestsException.class,
				() -> limiter.acquire("k", 3, Duration.ofMinutes(10), "slow down"));
		assertEquals("slow down", e.getMessage());
		assertEquals(600, e.getRetryAfterSeconds());

		clock.millis.addAndGet(Duration.ofMinutes(10).toMillis());
		limiter.acquire("k", 3, Duration.ofMinutes(10), "slow down");
	}

	@Test
	void keysAreCountedSeparately() {
		RateLimiter limiter = new RateLimiter(new TestClock());
		limiter.acquire("a", 1, Duration.ofMinutes(1), "x");
		limiter.acquire("b", 1, Duration.ofMinutes(1), "x");
		assertThrows(RateLimiter.TooManyRequestsException.class, () -> limiter.acquire("a", 1, Duration.ofMinutes(1), "x"));
	}

	@Test
	void clientKeyUsesForwardedForBehindTheProxy() {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setRemoteAddr("10.0.0.1");
		assertEquals("10.0.0.1", OtpRateLimits.clientKey(req));
		req.addHeader("X-Forwarded-For", "203.0.113.7, 10.0.0.1");
		assertEquals("203.0.113.7", OtpRateLimits.clientKey(req));
	}

	@Test
	void sameEmailInDifferentCaseSharesTheLimit() {
		OtpRateLimits limits = new OtpRateLimits(new RateLimiter(new TestClock()));
		org.springframework.test.util.ReflectionTestUtils.setField(limits, "verifyPerEmail", 2);
		limits.beforeVerifying("A@x.com");
		limits.beforeVerifying(" a@x.com ");
		assertThrows(RateLimiter.TooManyRequestsException.class, () -> limits.beforeVerifying("a@X.com"));
	}
}
