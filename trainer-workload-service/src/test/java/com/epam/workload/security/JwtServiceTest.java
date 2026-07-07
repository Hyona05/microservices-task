package com.epam.workload.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Key;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtService unit tests")
class JwtServiceTest {

    private static final String SECRET =
            "bXlTdXBlclNlY3JldEtleUZvckpXVFRva2VuR2VuZXJhdGlvbjEyMw==";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
    }

    @Test
    @DisplayName("isTokenValid: returns true for a well-formed, non-expired token")
    void isTokenValid_validToken_returnsTrue() {
        String token = buildToken("main-service", 60_000);

        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid: returns false for an expired token")
    void isTokenValid_expiredToken_returnsFalse() {
        String token = buildToken("main-service", -60_000);

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: returns false for a garbage/invalid token")
    void isTokenValid_malformedToken_returnsFalse() {
        assertThat(jwtService.isTokenValid("not-a-jwt-token")).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: returns false when signed with a different secret")
    void isTokenValid_wrongSignature_returnsFalse() {
        Key otherKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode("YW5vdGhlci1zZWNyZXQta2V5LWZvci10ZXN0LXB1cnBvc2Utb25seQ=="));
        String token = Jwts.builder()
                .setSubject("main-service")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(otherKey, SignatureAlgorithm.HS256)
                .compact();

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    @DisplayName("extractSubject: returns the subject embedded in the token")
    void extractSubject_returnsSubject() {
        String token = buildToken("main-service", 60_000);

        assertThat(jwtService.extractSubject(token)).isEqualTo("main-service");
    }

    private String buildToken(String subject, long expiresInMillis) {
        Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis() - 1_000))
                .setExpiration(new Date(System.currentTimeMillis() + expiresInMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
