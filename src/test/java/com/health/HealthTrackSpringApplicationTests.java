package com.health;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole application, which needs a reachable PostgreSQL database.
 * It only runs when DB_URL is set as an environment variable, so CI and the
 * Docker build (which have no database) run every other test without it.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class HealthTrackSpringApplicationTests {

	@Test
	void contextLoads() {
	}

}
