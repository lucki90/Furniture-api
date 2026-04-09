package pl.lucki.furniture_api.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.exception.AuthenticationException;

/**
 * Utility to extract current user identity from SecurityContext.
 * Replaces all hardcoded CURRENT_USER_ID = 1L across services.
 */
@Component
public class CurrentUserProvider {

    /**
     * Returns the ID of the currently authenticated user.
     *
     * @throws IllegalStateException if no user is authenticated
     */
    public Long getCurrentUserId() {
        return getAuthenticatedUser().userId();
    }

    /**
     * Returns the role of the currently authenticated user.
     */
    public String getCurrentRole() {
        return getAuthenticatedUser().role();
    }

    /**
     * Returns true if the current user has the ADMIN role.
     */
    public boolean isAdmin() {
        return "ADMIN".equals(getCurrentRole());
    }

    private AuthenticatedUser getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new AuthenticationException(
                    "ex.auth.not.authenticated",
                    "No authenticated user in SecurityContext");
        }
        return user;
    }
}
