package com.health.services;

import java.time.Duration;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Limits for the verification-code endpoints. Sending is limited per address, per
 * client and app-wide (the app-wide cap protects the Supabase email quota even if an
 * attacker rotates addresses and IPs). Checking codes is limited per address, so a
 * 6-digit code can't be brute-forced.
 */
@Component
public class OtpRateLimits {

	private final RateLimiter limiter;

	@Value("${app.ratelimit.otp-send-per-email:3}")
	private int sendPerEmail;           // per 10 minutes

	@Value("${app.ratelimit.otp-send-per-email-daily:10}")
	private int sendPerEmailDaily;      // per 24 hours

	@Value("${app.ratelimit.otp-send-per-client:10}")
	private int sendPerClient;          // per hour

	@Value("${app.ratelimit.otp-send-global:100}")
	private int sendGlobal;             // per hour, whole app

	@Value("${app.ratelimit.otp-verify-per-email:5}")
	private int verifyPerEmail;         // per 15 minutes

	public OtpRateLimits(RateLimiter limiter) {
		this.limiter = limiter;
	}

	public void beforeSending(String email, HttpServletRequest request) {
		String address = normalise(email);
		// Cheapest-to-hit first, so a blocked caller doesn't use up the wider limits.
		limiter.acquire("otp-send:email:" + address, sendPerEmail, Duration.ofMinutes(10),
				"Too many codes requested for this email. Please wait a few minutes and try again.");
		limiter.acquire("otp-send:email-day:" + address, sendPerEmailDaily, Duration.ofDays(1),
				"Too many codes requested for this email today. Please try again tomorrow.");
		limiter.acquire("otp-send:client:" + clientKey(request), sendPerClient, Duration.ofHours(1),
				"Too many codes requested. Please try again later.");
		limiter.acquire("otp-send:global", sendGlobal, Duration.ofHours(1),
				"We're sending a lot of codes right now. Please try again in a little while.");
	}

	public void beforeVerifying(String email) {
		limiter.acquire("otp-verify:email:" + normalise(email), verifyPerEmail, Duration.ofMinutes(15),
				"Too many attempts with this code. Please wait 15 minutes or request a new code.");
	}

	private static String normalise(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

	/**
	 * The caller's IP. Behind Render's proxy getRemoteAddr() is the proxy, so use the
	 * first X-Forwarded-For entry. A client can fake that header, which only helps it
	 * dodge this one limit: the per-email and app-wide limits still apply.
	 */
	static String clientKey(HttpServletRequest request) {
		if (request == null) {
			return "unknown";
		}
		String forwarded = request.getHeader("X-Forwarded-For");
		if (forwarded != null && !forwarded.isBlank()) {
			return forwarded.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}
}
