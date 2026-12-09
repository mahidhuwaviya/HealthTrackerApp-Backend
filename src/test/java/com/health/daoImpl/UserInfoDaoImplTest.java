package com.health.daoImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.health.dto.OtpVerificationRequestDTO;
import com.health.pojo.UserInfo;
import com.health.pojo.enums.getOtpType;
import com.health.repo.UserInfoRepo;
import com.health.services.JwtService;
import com.health.services.SupabaseEmailService;

@ExtendWith(MockitoExtension.class)
class UserInfoDaoImplTest {

	@Mock private UserInfoRepo userRepo;
	@Mock private SupabaseEmailService emailService;
	@Mock private JwtService jwtService;
	@Mock private PasswordEncoder passwordEncoder;

	@InjectMocks private UserInfoDaoImpl dao;

	private static OtpVerificationRequestDTO req(String email, String otp) {
		return new OtpVerificationRequestDTO(email, otp, getOtpType.UpdateEmail);
	}

	// --- UpdateUserEmail ---

	@Test
	void updateEmailRequiresLoggedInUser() {
		assertThrows(IllegalArgumentException.class, () -> dao.UpdateUserEmail(req("new@x.com", "123456"), null, null));
		verify(userRepo, never()).saveAndFlush(any());
	}

	@Test
	void updateEmailRejectsWrongOtp() {
		when(userRepo.findByUserEmail("new@x.com")).thenReturn(Optional.empty());
		when(emailService.verifyEmailOtp("new@x.com", "000000"))
				.thenThrow(new IllegalArgumentException("Invalid or expired verification code"));

		assertThrows(IllegalArgumentException.class,
				() -> dao.UpdateUserEmail(req("new@x.com", "000000"), null, "me@x.com"));
		verify(userRepo, never()).saveAndFlush(any());
	}

	@Test
	void updateEmailRejectsEmailAlreadyInUse() {
		when(userRepo.findByUserEmail("taken@x.com")).thenReturn(Optional.of(new UserInfo()));

		assertThrows(IllegalArgumentException.class,
				() -> dao.UpdateUserEmail(req("taken@x.com", "123456"), null, "me@x.com"));
		verify(emailService, never()).verifyEmailOtp(anyString(), anyString());
	}

	@Test
	void updateEmailChangesOnlyTheLoggedInUser() throws Exception {
		UserInfo me = new UserInfo();
		me.setUserEmail("me@x.com");
		when(userRepo.findByUserEmail("new@x.com")).thenReturn(Optional.empty());
		when(userRepo.findByUserEmail("me@x.com")).thenReturn(Optional.of(me));
		when(emailService.verifyEmailOtp("new@x.com", "123456")).thenReturn(true);
		when(jwtService.generateToken("new@x.com")).thenReturn("token");

		String token = dao.UpdateUserEmail(req("new@x.com", "123456"), null, "me@x.com");

		assertEquals("token", token);
		assertEquals("new@x.com", me.getUserEmail());
		verify(userRepo).saveAndFlush(me);
	}
}
