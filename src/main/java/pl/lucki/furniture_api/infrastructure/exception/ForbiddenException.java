package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Exception for domain-level authorization failures: the user is authenticated but not permitted to perform the
 * requested operation on a specific resource (HTTP 403 Forbidden).
 *
 * <p>Distinct from {@link AuthenticationException} (HTTP 401) which signals that the request
 * lacks valid credentials. Use this class when the user <em>is</em> authenticated but does not own or have access
 * rights to the target resource.
 * </p>
 *
 * <p>Examples: trying to edit another user's board variant, accessing a project you don't own.</p>
 */
public class ForbiddenException extends BaseIdException {

    public ForbiddenException(String code, String logMessage) {
        super(code, logMessage);
    }
}
