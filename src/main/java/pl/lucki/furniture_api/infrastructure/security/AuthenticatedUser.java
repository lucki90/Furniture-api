package pl.lucki.furniture_api.infrastructure.security;

/**
 * Holds authenticated user data extracted from JWT token.
 * Stored as principal in SecurityContext.
 */
public record AuthenticatedUser(Long userId, String email, String role) {
}
