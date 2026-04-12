package pl.lucki.furniture_api.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.lucki.furniture_api.infrastructure.exception.AuthenticationException;

@DisplayName("CurrentUserProvider")
class CurrentUserProviderTest {

    private final CurrentUserProvider provider = new CurrentUserProvider();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("getCurrentUserId() returns userId from SecurityContext")
    void shouldReturnUserId() {
        setAuthentication(42L, "test@example.com", "USER");

        assertThat(provider.getCurrentUserId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("getCurrentRole() returns role from SecurityContext")
    void shouldReturnRole() {
        setAuthentication(1L, "admin@test.com", "ADMIN");

        assertThat(provider.getCurrentRole()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("isAdmin() returns true for ADMIN role")
    void shouldReturnTrueForAdmin() {
        setAuthentication(1L, "admin@test.com", "ADMIN");

        assertThat(provider.isAdmin()).isTrue();
    }

    @Test
    @DisplayName("isAdmin() returns false for USER role")
    void shouldReturnFalseForUser() {
        setAuthentication(2L, "user@test.com", "USER");

        assertThat(provider.isAdmin()).isFalse();
    }

    @Test
    @DisplayName("getCurrentUserId() throws when no authentication")
    void shouldThrowWhenNoAuthentication() {
        SecurityContextHolder.clearContext();
        AuthenticationException exception = assertThrows(AuthenticationException.class,
                provider::getCurrentUserId);

        assertEquals("ex.auth.not.authenticated", exception.getCode());
        assertEquals("No authenticated user in SecurityContext", exception.getLogMessage());

    }

    @Test
    @DisplayName("getCurrentUserId() throws when principal is not AuthenticatedUser")
    void shouldThrowWhenWrongPrincipalType() {
        // arrange
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "string-principal", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        // act
        AuthenticationException exception = assertThrows(AuthenticationException.class, provider::getCurrentUserId);

        // assert
        assertEquals("ex.auth.not.authenticated", exception.getCode());
        assertEquals("No authenticated user in SecurityContext", exception.getLogMessage());
    }

    private void setAuthentication(Long userId, String email, String role) {
        AuthenticatedUser user = new AuthenticatedUser(userId, email, role);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
