package com.health.config;

import java.security.SecureRandom;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.health.pojo.UserInfo;
import com.health.repo.UserInfoRepo;

/**
 * One-time cleanup: Google accounts created before the fix all share the
 * password app.outhSecretPasswordforNewUsers. After startup (once the server
 * is already accepting requests), give every account that still has that
 * password a random one nobody knows.
 *
 * Idempotent: once replaced, a password no longer matches, so later runs
 * change nothing. Safe to delete once it has run in production.
 */
@Component
public class SharedOAuthPasswordCleanup {

	private static final Logger log = LoggerFactory.getLogger(SharedOAuthPasswordCleanup.class);
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private final UserInfoRepo userRepo;
	private final PasswordEncoder passwordEncoder;
	private final String sharedPassword;

	public SharedOAuthPasswordCleanup(UserInfoRepo userRepo, PasswordEncoder passwordEncoder,
			@Value("${app.outhSecretPasswordforNewUsers:}") String sharedPassword) {
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
		this.sharedPassword = sharedPassword;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void replaceSharedPasswords() {
		if (sharedPassword == null || sharedPassword.isBlank()) {
			return;
		}
		try {
			int replaced = 0;
			for (UserInfo user : userRepo.findAll()) {
				String hash = user.getUserPasswordHash();
				if (hash != null && passwordEncoder.matches(sharedPassword, hash)) {
					user.setUserPasswordHash(passwordEncoder.encode(randomPassword()));
					userRepo.save(user);
					replaced++;
				}
			}
			log.info("Shared OAuth password cleanup: replaced {} account password(s)", replaced);
		} catch (Exception e) {
			// Never block the app; it will retry on the next start.
			log.warn("Shared OAuth password cleanup failed: {}", e.getMessage());
		}
	}

	private static String randomPassword() {
		byte[] bytes = new byte[32];
		SECURE_RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}
}
