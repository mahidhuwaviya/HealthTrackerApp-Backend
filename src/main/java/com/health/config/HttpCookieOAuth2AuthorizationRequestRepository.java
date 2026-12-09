package com.health.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.SerializationUtils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Stores the OAuth2 authorization request in a cookie between the redirect to
 * Google and the callback.
 *
 * The cookie value is "<payload>.<signature>", where the signature is an
 * HMAC-SHA256 of the payload keyed with app.secretkey. The payload is only
 * deserialized after the signature has been verified, so a client cannot make
 * the server deserialize data it did not create itself. Deserialization is
 * additionally restricted to JDK and Spring Security classes.
 */
@Component
public class HttpCookieOAuth2AuthorizationRequestRepository
        implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    public static final String OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME = "oauth2_auth_request";
    private static final int COOKIE_EXPIRE_SECONDS = 180;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    // Only classes an OAuth2AuthorizationRequest is built from; everything else is rejected.
    private static final ObjectInputFilter DESERIALIZATION_FILTER = ObjectInputFilter.Config.createFilter(
            "maxdepth=20;maxrefs=1000;maxbytes=16384;java.base/*;org.springframework.security.**;!*");

    private final byte[] signingKey;

    public HttpCookieOAuth2AuthorizationRequestRepository(@Value("${app.secretkey}") String secretKey) {
        this.signingKey = secretKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        return fetchCookie(request, OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME)
                .map(cookie -> deserialize(cookie.getValue()))
                .orElse(null);
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authRequest, HttpServletRequest request, HttpServletResponse response) {
        if (authRequest == null) {
            deleteCookie(request, response, OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME);
            return;
        }
        String encodedRequest = serialize(authRequest);

        ResponseCookie cookie = ResponseCookie.from(OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME, encodedRequest)
                .path("/")
                .httpOnly(true)
                .secure(true)    // Required for Render (HTTPS)
                .sameSite("None") // THIS FIXES THE CROSS-SITE BLOCKING
                .maxAge(COOKIE_EXPIRE_SECONDS)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }


    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request, HttpServletResponse response) {
        return this.loadAuthorizationRequest(request);
    }

    // --- Helper Methods ---
    private Optional<Cookie> fetchCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) return Optional.of(cookie);
            }
        }
        return Optional.empty();
    }

    private void deleteCookie(HttpServletRequest request, HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private String serialize(OAuth2AuthorizationRequest authRequest) {
        byte[] payload = SerializationUtils.serialize(authRequest);
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return encoder.encodeToString(payload) + "." + encoder.encodeToString(sign(payload));
    }

    private OAuth2AuthorizationRequest deserialize(String value) {
        try {
            int dot = value.indexOf('.');
            if (dot <= 0) {
                return null; // unsigned or malformed cookie
            }
            Base64.Decoder decoder = Base64.getUrlDecoder();
            byte[] payload = decoder.decode(value.substring(0, dot));
            byte[] signature = decoder.decode(value.substring(dot + 1));

            // Verify before deserializing anything; constant-time comparison.
            if (!MessageDigest.isEqual(sign(payload), signature)) {
                return null;
            }

            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(payload))) {
                in.setObjectInputFilter(DESERIALIZATION_FILTER);
                Object obj = in.readObject();
                return (obj instanceof OAuth2AuthorizationRequest req) ? req : null;
            }
        } catch (Exception e) {
            return null; // Triggers a clean re-login instead of a crash
        }
    }

    private byte[] sign(byte[] payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            return mac.doFinal(payload);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign OAuth2 authorization request cookie", e);
        }
    }
}
