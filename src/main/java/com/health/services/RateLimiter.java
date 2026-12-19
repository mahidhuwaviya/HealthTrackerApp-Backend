package com.health.services;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Small in-memory sliding-window limiter. Counts live in this process, so they reset
 * on restart and are per instance: fine for a single Render instance. With several
 * instances, move the counters to Redis (or use Bucket4j with a shared store).
 */
@Component
public class RateLimiter {

	/** Thrown when a limit is hit; GlobalExceptionHandler turns it into 429. */
	public static class TooManyRequestsException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		private final long retryAfterSeconds;

		public TooManyRequestsException(String message, long retryAfterSeconds) {
			super(message);
			this.retryAfterSeconds = retryAfterSeconds;
		}

		public long getRetryAfterSeconds() {
			return retryAfterSeconds;
		}
	}

	private static final int PURGE_ABOVE_KEYS = 10_000;

	private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();
	private final Clock clock;

	public RateLimiter() {
		this(Clock.systemUTC());
	}

	RateLimiter(Clock clock) {
		this.clock = clock;
	}

	/**
	 * Records one attempt for {@code key}, or throws if {@code max} attempts were
	 * already made within {@code window}. A refused attempt is not counted.
	 */
	public void acquire(String key, int max, Duration window, String message) {
		long now = clock.millis();
		long windowMs = window.toMillis();
		Deque<Long> times = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
		synchronized (times) {
			while (!times.isEmpty() && times.peekFirst() <= now - windowMs) {
				times.pollFirst();
			}
			if (times.size() >= max) {
				long retryAfterMs = times.peekFirst() + windowMs - now;
				throw new TooManyRequestsException(message, Math.max(1, retryAfterMs / 1000));
			}
			times.addLast(now);
		}
		if (hits.size() > PURGE_ABOVE_KEYS) {
			purge(now, Duration.ofDays(1).toMillis());
		}
	}

	/** Forget keys with no attempt in the longest window we use. */
	private void purge(long now, long maxWindowMs) {
		hits.entrySet().removeIf(e -> {
			synchronized (e.getValue()) {
				Long last = e.getValue().peekLast();
				return last == null || last <= now - maxWindowMs;
			}
		});
	}
}
