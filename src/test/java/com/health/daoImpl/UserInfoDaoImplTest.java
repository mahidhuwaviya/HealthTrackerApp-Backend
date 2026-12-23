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

	// --- Google (OAuth) users ---

	@Test
	void newGoogleUserGetsRandomPasswordNotSharedSecret() throws Exception {
		org.springframework.test.util.ReflectionTestUtils.setField(dao, "outhSecretPasswordforNewUsers", "shared-secret");
		when(userRepo.findByUserEmail("g@x.com")).thenReturn(Optional.empty());
		when(userRepo.save(any(UserInfo.class))).thenAnswer(inv -> inv.getArgument(0));
		when(passwordEncoder.encode(anyString())).thenAnswer(inv -> "hash:" + inv.getArgument(0));

		dao.UserLoginUsingOauth("g@x.com");

		org.mockito.ArgumentCaptor<CharSequence> raw = org.mockito.ArgumentCaptor.forClass(CharSequence.class);
		verify(passwordEncoder).encode(raw.capture());
		org.junit.jupiter.api.Assertions.assertNotEquals("shared-secret", raw.getValue().toString());
		assertEquals(32, raw.getValue().length());
	}

	// --- Registration ---

	@Test
	void registrationRequiresValidOtp() {
		when(userRepo.findByUserEmail("new@x.com")).thenReturn(Optional.empty());
		when(emailService.verifyEmailOtp("new@x.com", "000000"))
				.thenThrow(new IllegalArgumentException("Invalid or expired verification code"));

		assertThrows(IllegalArgumentException.class, () -> dao.registerVerifiedUser("new@x.com", "000000", "secret1"));
		verify(userRepo, never()).save(any());
	}

	@Test
	void registrationRejectsMissingOtp() {
		assertThrows(IllegalArgumentException.class, () -> dao.registerVerifiedUser("new@x.com", null, "secret1"));
		verify(emailService, never()).verifyEmailOtp(anyString(), anyString());
	}

	@Test
	void registrationWithValidOtpCreatesAccountWithUniqueUserName() throws Exception {
		when(userRepo.findByUserEmail("john@yahoo.com")).thenReturn(Optional.empty());
		when(emailService.verifyEmailOtp("john@yahoo.com", "123456")).thenReturn(true);
		when(userRepo.findByUserName("john")).thenReturn(Optional.of(new UserInfo()));
		when(passwordEncoder.encode("secret1")).thenReturn("hash");
		when(userRepo.save(any(UserInfo.class))).thenAnswer(inv -> inv.getArgument(0));
		when(jwtService.generateToken("john@yahoo.com")).thenReturn("token");

		assertEquals("token", dao.registerVerifiedUser("john@yahoo.com", "123456", "secret1"));

		org.mockito.ArgumentCaptor<UserInfo> saved = org.mockito.ArgumentCaptor.forClass(UserInfo.class);
		verify(userRepo).save(saved.capture());
		org.junit.jupiter.api.Assertions.assertTrue(saved.getValue().getUserName().startsWith("john-"));
	}

	@Test
	void passwordLengthIsChecked() {
		assertThrows(IllegalArgumentException.class, () -> UserInfoDaoImpl.validatePassword("12345"));
		assertThrows(IllegalArgumentException.class, () -> UserInfoDaoImpl.validatePassword("x".repeat(41)));
		UserInfoDaoImpl.validatePassword("123456");
	}

	@Test
	void randomPasswordsAreUnique() {
		org.junit.jupiter.api.Assertions.assertNotEquals(
				UserInfoDaoImpl.randomUnusablePassword(), UserInfoDaoImpl.randomUnusablePassword());
	}

	// --- OTP requests ---

	@Test
	void newEmailOtpRefusesAddressAlreadyInUse() {
		when(userRepo.findByUserEmail("taken@x.com")).thenReturn(Optional.of(new UserInfo()));
		assertThrows(IllegalArgumentException.class, () -> dao.sendOtpforVerifyEmail(req("taken@x.com", null)));
		verify(emailService, never()).sendOtpEmailForVerifyEmailToNewEmails(anyString());
	}

	@Test
	void newEmailOtpIsSentForUnusedAddress() throws Exception {
		when(userRepo.findByUserEmail("new@x.com")).thenReturn(Optional.empty());
		dao.sendOtpforVerifyEmail(req("new@x.com", null));
		verify(emailService).sendOtpEmailForVerifyEmailToNewEmails("new@x.com");
	}

	@Test
	void passwordResetOtpForUnknownEmailSendsNothingButLooksTheSame() throws Exception {
		when(userRepo.findByUserEmail("nobody@x.com")).thenReturn(Optional.empty());
		assertEquals("email sent", dao.sendOtpforUpdatePassword(req("nobody@x.com", null)));
		verify(emailService, never()).sendOtpEmailForForgotPassword(anyString());
	}

	@Test
	void passwordResetOtpIsSentForExistingAccount() throws Exception {
		when(userRepo.findByUserEmail("user@x.com")).thenReturn(Optional.of(new UserInfo()));
		assertEquals("email sent", dao.sendOtpforUpdatePassword(req("user@x.com", null)));
		verify(emailService).sendOtpEmailForForgotPassword("user@x.com");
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
