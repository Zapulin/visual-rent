package edu.uoc.epcsd.user.infrastructure.security;

import edu.uoc.epcsd.user.domain.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void generateToken_and_extracts_work_and_getters_return_values() throws Exception {
        JwtService svc = new JwtService();
        String secret = "s3cr3t-key";
        long expiration = 3600L;
        String cookieName = "my-token";

        setPrivateField(svc, "secret", secret);
        setPrivateField(svc, "expirationSeconds", expiration);
        setPrivateField(svc, "cookieName", cookieName);

        User u = User.builder().id(1L).email("user@example.com").role("ADMIN").build();

        String token = svc.generateToken(u);
        assertNotNull(token);

        assertTrue(svc.isTokenValid(token));
        assertEquals("user@example.com", svc.extractEmail(token));
        assertEquals("ADMIN", svc.extractRole(token));
        assertEquals(cookieName, svc.getCookieName());
        assertEquals(expiration, svc.getExpirationSeconds());
    }

    @Test
    void isTokenValid_returns_false_for_malformed_and_for_different_secret() throws Exception {
        JwtService svc = new JwtService();
        String secret = "right-secret";
        setPrivateField(svc, "secret", secret);

        // malformed token
        assertFalse(svc.isTokenValid("this-is-not-a-jwt"));

        // token signed with another secret -> invalid signature
        String otherSecret = "wrong-secret";
        String tokenWithOtherSecret = Jwts.builder()
                .setSubject("a@b.c")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 10000))
                .signWith(SignatureAlgorithm.HS256, otherSecret.getBytes(StandardCharsets.UTF_8))
                .compact();

        assertFalse(svc.isTokenValid(tokenWithOtherSecret));
    }

    @Test
    void extractRole_returns_null_when_no_role_claim_present() throws Exception {
        JwtService svc = new JwtService();
        String secret = "secret-for-norole";
        setPrivateField(svc, "secret", secret);

        String tokenNoRole = Jwts.builder()
                .setSubject("no-role@example.com")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 10000))
                // note: no role claim
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();

        assertTrue(svc.isTokenValid(tokenNoRole));
        assertEquals("no-role@example.com", svc.extractEmail(tokenNoRole));
        assertNull(svc.extractRole(tokenNoRole));
    }

    @Test
    void extractEmail_throws_on_invalid_token() throws Exception {
        JwtService svc = new JwtService();
        String secret = "abc";
        setPrivateField(svc, "secret", secret);

        // token signed with different secret will cause parse exception
        String tokenWrong = Jwts.builder()
                .setSubject("x@x.x")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 10000))
                .signWith(SignatureAlgorithm.HS256, "other".getBytes(StandardCharsets.UTF_8))
                .compact();

        assertFalse(svc.isTokenValid(tokenWrong));
        assertThrows(Exception.class, () -> svc.extractEmail(tokenWrong));
    }
}
