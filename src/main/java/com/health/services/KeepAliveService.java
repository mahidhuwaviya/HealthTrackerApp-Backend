package com.health.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Occasional ping of the free-tier Render service and Supabase database.
 *
 * Every KEEPALIVE_INTERVAL_MINUTES, default 120 (on the scheduler thread, never on a user request thread):
 *  1. Calls this service's own public URL, which Render counts as inbound
 *     traffic.
 *  2. Runs "SELECT 1" so the Supabase project registers database activity.
 *
 * The default is deliberately longer than Render's 15-minute idle limit: the service
 * sleeps when nobody uses it, which leaves the shared monthly free hours for other
 * projects. While asleep this timer is stopped too, so it cannot wake the service;
 * the next visitor does (with a slow first load). To keep it always awake, set
 * KEEPALIVE_INTERVAL_MINUTES=12 (in .env locally, or Environment on Render).
 *
 * Enabled automatically on Render (which sets RENDER=true and
 * RENDER_EXTERNAL_URL); does nothing when run locally. Failures are only
 * logged, never thrown.
 */
@Service
public class KeepAliveService {

	private static final Logger log = LoggerFactory.getLogger(KeepAliveService.class);
	private static final int TIMEOUT_MS = 10_000;

	private final JdbcTemplate jdbcTemplate;
	private final RestTemplate restTemplate;
	private final boolean enabled;
	private final String baseUrl;

	public KeepAliveService(JdbcTemplate jdbcTemplate,
			@Value("${app.keepalive.enabled:${RENDER:false}}") boolean enabled,
			@Value("${app.keepalive.url:${RENDER_EXTERNAL_URL:}}") String baseUrl) {
		this.jdbcTemplate = jdbcTemplate;
		this.enabled = enabled;
		this.baseUrl = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");

		// Dedicated client with timeouts so a slow response can never pile up.
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(TIMEOUT_MS);
		factory.setReadTimeout(TIMEOUT_MS);
		this.restTemplate = new RestTemplate(factory);

		log.info("Keep-alive {}", enabled ? "enabled (url: " + (this.baseUrl.isEmpty() ? "none" : this.baseUrl) + ")" : "disabled");
	}

	@Scheduled(initialDelayString = "PT2M", fixedDelayString = "PT${KEEPALIVE_INTERVAL_MINUTES:120}M")
	public void keepAlive() {
		if (!enabled) {
			return;
		}
		pingSelf();
		pingDatabase();
	}

	private void pingSelf() {
		if (baseUrl.isEmpty()) {
			return;
		}
		try {
			restTemplate.getForObject(baseUrl + "/api/health", String.class);
		} catch (Exception e) {
			log.warn("Keep-alive self ping failed: {}", e.getMessage());
		}
	}

	private void pingDatabase() {
		try {
			jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		} catch (Exception e) {
			log.warn("Keep-alive database ping failed: {}", e.getMessage());
		}
	}
}
