package com.health.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.health.pojo.UserInfo;
import com.health.repo.UserInfoRepo;

class SharedOAuthPasswordCleanupTest {

	private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // low cost: fast tests

	private UserInfo user(String email, String rawPassword) {
		UserInfo u = new UserInfo();
		u.setUserEmail(email);
		u.setUserPasswordHash(encoder.encode(rawPassword));
		return u;
	}

	@Test
	void replacesOnlyAccountsWithTheSharedPassword() {
		UserInfo google = user("g@x.com", "shared-secret");
		UserInfo normal = user("n@x.com", "my-own-password");
		String normalHashBefore = normal.getUserPasswordHash();
		UserInfoRepo repo = mock(UserInfoRepo.class);
		when(repo.findAll()).thenReturn(List.of(google, normal));

		new SharedOAuthPasswordCleanup(repo, encoder, "shared-secret").replaceSharedPasswords();

		assertNotEquals(true, encoder.matches("shared-secret", google.getUserPasswordHash()));
		assertEquals(normalHashBefore, normal.getUserPasswordHash());
		verify(repo).save(google);
		verify(repo, never()).save(normal);
	}

	@Test
	void doesNothingWhenSharedPasswordNotConfigured() {
		UserInfoRepo repo = mock(UserInfoRepo.class);
		new SharedOAuthPasswordCleanup(repo, encoder, "").replaceSharedPasswords();
		verify(repo, never()).findAll();
	}

	@Test
	void neverThrows() {
		UserInfoRepo repo = mock(UserInfoRepo.class);
		when(repo.findAll()).thenThrow(new RuntimeException("db down"));
		new SharedOAuthPasswordCleanup(repo, encoder, "shared-secret").replaceSharedPasswords();
		verify(repo, never()).save(any());
	}
}
