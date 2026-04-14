package cn.edu.swu.rbac.security;

import cn.edu.swu.rbac.config.JwtConfig;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private JwtConfig jwtConfig;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        jwtConfig = new JwtConfig();
        jwtConfig.setSecret("ThisIsAVerySecureSecretKeyForJWTTokenGenerationAndValidation123");
        jwtConfig.setExpiration(3600000L);
        jwtConfig.setHeader("Authorization");
        jwtConfig.setPrefix("Bearer");

        jwtTokenProvider = new JwtTokenProvider(jwtConfig);
        jwtTokenProvider.init();

        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_USER")
        );
        authentication = new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                authorities
        );
    }

    @Test
    void testGenerateToken_ShouldReturnValidToken() {
        String token = jwtTokenProvider.generateToken(authentication);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void testGetUsernameFromToken_ShouldReturnCorrectUsername() {
        String token = jwtTokenProvider.generateToken(authentication);

        String username = jwtTokenProvider.getUsernameFromToken(token);

        assertEquals("testuser", username);
    }

    @Test
    void testValidateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtTokenProvider.generateToken(authentication);

        boolean isValid = jwtTokenProvider.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_WithInvalidSignature_ShouldReturnFalse() {
        String token = jwtTokenProvider.generateToken(authentication);
        String invalidToken = token + "invalid";

        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testValidateToken_WithEmptyToken_ShouldReturnFalse() {
        boolean isValid = jwtTokenProvider.validateToken("");

        assertFalse(isValid);
    }

    @Test
    void testGetAuthentication_ShouldReturnValidAuthentication() {
        String token = jwtTokenProvider.generateToken(authentication);

        Authentication result = jwtTokenProvider.getAuthentication(token);

        assertNotNull(result);
        assertEquals("testuser", result.getName());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void testGetExpirationDateFromToken_ShouldReturnFutureDate() {
        String token = jwtTokenProvider.generateToken(authentication);

        Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testIsTokenExpired_WithValidToken_ShouldReturnFalse() {
        String token = jwtTokenProvider.generateToken(authentication);

        boolean isExpired = jwtTokenProvider.isTokenExpired(token);

        assertFalse(isExpired);
    }

    @Test
    void testIsTokenExpired_WithInvalidToken_ShouldReturnTrue() {
        boolean isExpired = jwtTokenProvider.isTokenExpired("invalid.token.here");

        assertTrue(isExpired);
    }

    @Test
    void testTokenContainsAuthorities_ShouldPreserveRoles() {
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN"),
                new SimpleGrantedAuthority("ROLE_USER")
        );
        Authentication multiRoleAuth = new UsernamePasswordAuthenticationToken(
                "admin",
                null,
                authorities
        );

        String token = jwtTokenProvider.generateToken(multiRoleAuth);
        Authentication result = jwtTokenProvider.getAuthentication(token);

        assertEquals(2, result.getAuthorities().size());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }
}
