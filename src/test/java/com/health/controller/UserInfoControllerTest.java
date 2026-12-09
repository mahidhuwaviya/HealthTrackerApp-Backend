package com.health.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import com.health.daoImpl.UserInfoDaoImpl;

class UserInfoControllerTest {

	private final UserInfoDaoImpl dao = mock(UserInfoDaoImpl.class);
	private final UserInfoController controller = new UserInfoController(dao);

	@Test
	void deleteAccountDeletesOnlyTheLoggedInUser() throws Exception {
		Principal me = () -> "me@x.com";
		when(dao.DeleteUserAccount("me@x.com")).thenReturn(true);
		MockHttpServletResponse response = new MockHttpServletResponse();

		ResponseEntity<Boolean> result = controller.deleterUser(me, response);

		assertEquals(200, result.getStatusCode().value());
		verify(dao).DeleteUserAccount("me@x.com");
		assertTrue(response.getHeader(HttpHeaders.SET_COOKIE).contains("Max-Age=0"));
	}

	@Test
	void deleteAccountWithoutLoginIsRejected() throws Exception {
		ResponseEntity<Boolean> result = controller.deleterUser(null, new MockHttpServletResponse());

		assertEquals(401, result.getStatusCode().value());
		verify(dao, never()).DeleteUserAccount(anyString());
	}
}
