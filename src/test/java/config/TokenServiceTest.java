package config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenServiceTest {

    @Test
    void issuesAndDecodesJwtWithRolesWithoutPrefix() {
        String rawSecret = "test-secret-key-at-least-32-bytes-long-1234";
        SecretKey key = new SecretKeySpec(rawSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        TokenService tokenService = new TokenService(new NimbusJwtEncoder(new ImmutableSecret<>(key)));
        JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        var auth = UsernamePasswordAuthenticationToken.authenticated(
                "lead",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_LEAD"))
        );

        String token = tokenService.issue(auth);
        Jwt decoded = decoder.decode(token);

        assertEquals("lead", decoded.getSubject());
        assertEquals(List.of("LEAD"), decoded.getClaimAsStringList("roles"));
        assertTrue(decoded.getExpiresAt().isAfter(Instant.now()));
    }
}