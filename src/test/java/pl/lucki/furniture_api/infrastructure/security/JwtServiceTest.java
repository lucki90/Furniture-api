package pl.lucki.furniture_api.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;

@DisplayName("JwtService")
class JwtServiceTest {

    // Base64-encoded 256-bit key for testing
    private static final String TEST_SECRET = "dGhpcyBpcyBhIHZlcnkgc2VjdXJlIGtleSBmb3IgZnVybml0dXJlLWFwaSBqd3Qgc2lnbmluZw==";
    private static final long ACCESS_EXPIRATION = 86400000L;   // 24h
    private static final long REFRESH_EXPIRATION = 604800000L; // 7d

    private JwtService jwtService;
    private AppUserEntity testUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, ACCESS_EXPIRATION, REFRESH_EXPIRATION);

        testUser = new AppUserEntity();
        testUser.setId(42L);
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");
    }

    @Nested
    @DisplayName("generateAccessToken()")
    class GenerateAccessToken {

        @Test
        @DisplayName("should generate a valid access token")
        void shouldGenerateValidToken() {
            String token = jwtService.generateAccessToken(testUser);

            assertThat(token).isNotBlank();
            assertThat(jwtService.isTokenValid(token)).isTrue();
        }

        @Test
        @DisplayName("should contain correct claims")
        void shouldContainCorrectClaims() {
            String token = jwtService.generateAccessToken(testUser);

            assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
            assertThat(jwtService.extractEmail(token)).isEqualTo("test@example.com");
            assertThat(jwtService.extractRole(token)).isEqualTo("USER");
        }

        @Test
        @DisplayName("should not be marked as refresh token")
        void shouldNotBeRefreshToken() {
            String token = jwtService.generateAccessToken(testUser);

            assertThat(jwtService.isRefreshToken(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("generateRefreshToken()")
    class GenerateRefreshToken {

        @Test
        @DisplayName("should generate a valid refresh token")
        void shouldGenerateValidToken() {
            String token = jwtService.generateRefreshToken(testUser);

            assertThat(token).isNotBlank();
            assertThat(jwtService.isTokenValid(token)).isTrue();
        }

        @Test
        @DisplayName("should contain user ID")
        void shouldContainUserId() {
            String token = jwtService.generateRefreshToken(testUser);

            assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
        }

        @Test
        @DisplayName("should be marked as refresh token")
        void shouldBeRefreshToken() {
            String token = jwtService.generateRefreshToken(testUser);

            assertThat(jwtService.isRefreshToken(token)).isTrue();
        }
    }

    @Nested
    @DisplayName("isTokenValid()")
    class TokenValidation {

        @Test
        @DisplayName("should return false for null token")
        void shouldReturnFalseForNull() {
            assertThat(jwtService.isTokenValid(null)).isFalse();
        }

        @Test
        @DisplayName("should return false for empty token")
        void shouldReturnFalseForEmpty() {
            assertThat(jwtService.isTokenValid("")).isFalse();
        }

        @Test
        @DisplayName("should return false for malformed token")
        void shouldReturnFalseForMalformed() {
            assertThat(jwtService.isTokenValid("not.a.jwt")).isFalse();
        }

        @Test
        @DisplayName("should return false for expired token")
        void shouldReturnFalseForExpired() {
            // Create service with 0ms expiration → token expires immediately
            JwtService expiredService = new JwtService(TEST_SECRET, 0, 0);
            String token = expiredService.generateAccessToken(testUser);

            assertThat(jwtService.isTokenValid(token)).isFalse();
        }

        @Test
        @DisplayName("should return false for token signed with different key")
        void shouldReturnFalseForTamperedKey() {
            String differentKey = "YW5vdGhlciBzZWNyZXQga2V5IGZvciB0ZXN0aW5nIGp3dCB0YW1wZXJpbmcgdGVzdA==";
            JwtService otherService = new JwtService(differentKey, ACCESS_EXPIRATION, REFRESH_EXPIRATION);
            String token = otherService.generateAccessToken(testUser);

            assertThat(jwtService.isTokenValid(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("Admin user claims")
    class AdminClaims {

        @Test
        @DisplayName("should contain ADMIN role for admin user")
        void shouldContainAdminRole() {
            testUser.setRole("ADMIN");
            String token = jwtService.generateAccessToken(testUser);

            assertThat(jwtService.extractRole(token)).isEqualTo("ADMIN");
        }
    }
}
