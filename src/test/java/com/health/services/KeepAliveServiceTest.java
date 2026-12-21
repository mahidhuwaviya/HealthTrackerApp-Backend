package com.health.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.FixedDelayTask;

class KeepAliveServiceTest {

	@Test
	void doesNothingWhenDisabled() {
		JdbcTemplate jdbc = mock(JdbcTemplate.class);
		new KeepAliveService(jdbc, false, "").keepAlive();
		verify(jdbc, never()).queryForObject(anyString(), eq(Integer.class));
	}

	@Test
	void pingsDatabaseWhenEnabled() {
		JdbcTemplate jdbc = mock(JdbcTemplate.class);
		new KeepAliveService(jdbc, true, "").keepAlive();
		verify(jdbc).queryForObject("SELECT 1", Integer.class);
	}

	@Test
	void neverThrowsOnFailure() {
		JdbcTemplate jdbc = mock(JdbcTemplate.class);
		when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenThrow(new RuntimeException("db down"));
		// unreachable URL: self ping fails fast and must be swallowed too
		KeepAliveService service = new KeepAliveService(jdbc, true, "http://127.0.0.1:1");
		assertDoesNotThrow(service::keepAlive);
	}

	@Test
	void intervalComesFromEnvWithDefault() {
		assertEquals(Duration.ofMinutes(120), scheduledInterval(Map.of()));
		assertEquals(Duration.ofMinutes(12), scheduledInterval(Map.of("KEEPALIVE_INTERVAL_MINUTES", "12")));
	}

	private static Duration scheduledInterval(Map<String, Object> env) {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", env));
			context.registerBean(JdbcTemplate.class, () -> mock(JdbcTemplate.class));
			context.register(SchedulingConfig.class, KeepAliveService.class);
			context.refresh();
			FixedDelayTask task = (FixedDelayTask) context.getBean(ScheduledAnnotationBeanPostProcessor.class)
					.getScheduledTasks().iterator().next().getTask();
			return task.getIntervalDuration();
		}
	}

	@EnableScheduling
	static class SchedulingConfig {
	}
}
