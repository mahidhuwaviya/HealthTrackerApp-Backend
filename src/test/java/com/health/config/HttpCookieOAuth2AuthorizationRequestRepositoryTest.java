package com.health.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.util.SerializationUtils;

import jakarta.servlet.http.Cookie;

class HttpCookieOAuth2AuthorizationRequestRepositoryTest {

    private static final String COOKIE = HttpCookieOAuth2AuthorizationRequestRepository.OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME;

    private final HttpCookieOAuth2AuthorizationRequestRepository repo =
            new HttpCookieOAuth2AuthorizationRequestRepository("test-secret-key-for-hmac-signing-only");

    private OAuth2AuthorizationRequest sampleRequest() {
        return OAuth2AuthorizationRequest.authorizationCode()
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .clientId("client-id")
                .redirectUri("https://backend.example/login/oauth2/code/google")
                .state("state-123")
                .attributes(a -> a.put("registration_id", "google"))
                .build();
    }

    private String savedCookieValue(OAuth2AuthorizationRequest authRequest) {
        MockHttpServletResponse response = new MockHttpServletResponse();
        repo.saveAuthorizationRequest(authRequest, new MockHttpServletRequest(), response);
        String header = response.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(header);
        return header.substring(COOKIE.length() + 1, header.indexOf(';'));
    }

    private OAuth2AuthorizationRequest loadWithCookie(String value) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(COOKIE, value));
        return repo.loadAuthorizationRequest(request);
    }

    @Test
    void roundTripsASignedRequest() {
        OAuth2AuthorizationRequest loaded = loadWithCookie(savedCookieValue(sampleRequest()));
        assertNotNull(loaded);
        assertEquals("state-123", loaded.getState());
        assertEquals("client-id", loaded.getClientId());
    }

    @Test
    void rejectsTamperedPayload() {
        String value = savedCookieValue(sampleRequest());
        String other = savedCookieValue(OAuth2AuthorizationRequest.from(sampleRequest()).state("attacker").build());
        // attacker's payload with the original signature
        String forged = other.substring(0, other.indexOf('.')) + value.substring(value.indexOf('.'));
        assertNull(loadWithCookie(forged));
    }

    @Test
    void rejectsUnsignedLegacyCookie() {
        String legacy = Base64.getUrlEncoder().encodeToString(SerializationUtils.serialize(sampleRequest()));
        assertNull(loadWithCookie(legacy));
    }

    @Test
    void rejectsGarbage() {
        assertNull(loadWithCookie("not-a-valid-cookie"));
        assertNull(loadWithCookie("abc.def"));
    }
}
