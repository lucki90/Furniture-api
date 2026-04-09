package pl.lucki.furniture_api.infrastructure.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.exception.AuthenticationException;
import pl.lucki.furniture_api.infrastructure.exception.ResourceConflictException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.LoginRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RegisterRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.AuthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserInfoResponse;

/**
 * Handles user registration, login and token refresh.
 * Creates UserSettings automatically on registration.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_SYSTEM = "SYSTEM";

    private final AppUserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Registers a new user with role USER.
     * Automatically creates default UserSettings.
     *
     * @throws ResourceConflictException if email already taken
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceConflictException(
                    "ex.auth.duplicate.email",
                    "Registration failed: email already exists");
        }

        AppUserEntity user = new AppUserEntity();
        user.setEmail(request.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(ROLE_USER);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(true);

        user = userRepository.save(user);
        log.info("Registered new user: id={}, email={}", user.getId(), user.getEmail());

        // Create default settings for the new user
        createDefaultSettings(user.getId());

        return buildAuthResponse(user);
    }

    /**
     * Authenticates user by email + password and returns JWT tokens.
     *
     * @throws AuthenticationException if credentials invalid or account inactive/system
     */
    public AuthResponse login(LoginRequest request) {
        AppUserEntity user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new AuthenticationException(
                        "ex.auth.invalid.credentials",
                        "Login failed: user not found"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AuthenticationException(
                    "ex.auth.account.deactivated",
                    "Login blocked: account is inactive");
        }

        if (ROLE_SYSTEM.equals(user.getRole())) {
            throw new AuthenticationException(
                    "ex.auth.invalid.credentials",
                    "Login blocked: SYSTEM role cannot use this endpoint");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationException(
                    "ex.auth.invalid.credentials",
                    "Login failed: password mismatch");
        }

        log.info("User logged in: id={}, email={}, role={}", user.getId(), user.getEmail(), user.getRole());
        return buildAuthResponse(user);
    }

    /**
     * Refreshes the access token using a valid refresh token.
     *
     * @throws AuthenticationException if refresh token is invalid
     */
    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken) || !jwtService.isRefreshToken(refreshToken)) {
            throw new AuthenticationException(
                    "ex.auth.invalid.refresh.token",
                    "Refresh failed: invalid or non-refresh token");
        }

        Long userId = jwtService.extractUserId(refreshToken);
        AppUserEntity user = userRepository.findById(userId)
                .filter(u -> Boolean.TRUE.equals(u.getIsActive()))
                .orElseThrow(() -> new AuthenticationException(
                        "ex.auth.user.not.found",
                        "Refresh failed: user missing or inactive"));

        log.debug("Token refreshed for user: id={}", userId);
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(AppUserEntity user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        UserInfoResponse userInfo = UserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userInfo)
                .build();
    }

    private void createDefaultSettings(Long userId) {
        UserSettingsEntity settings = new UserSettingsEntity();
        settings.setUserId(userId);
        // All other fields use database defaults
        userSettingsRepository.save(settings);
        log.debug("Created default settings for user: {}", userId);
    }
}
