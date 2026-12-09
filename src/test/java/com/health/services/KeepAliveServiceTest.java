package com.health.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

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
}
