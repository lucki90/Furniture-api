package pl.lucki.furniture_api.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lucki.furniture_api.infrastructure.exception.AuthenticationException;
import pl.lucki.furniture_api.infrastructure.exception.ResourceConflictException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.LoginRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RegisterRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.AuthResponse;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    @Mock
    private AppUserRepository userRepository;
    @Mock
    private UserSettingsRepository userSettingsRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AppUserEntity existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new AppUserEntity();
        existingUser.setId(10L);
        existingUser.setEmail("user@test.com");
        existingUser.setPassword("$2a$10$encodedPassword");
        existingUser.setRole("USER");
        existingUser.setFirstName("Jan");
        existingUser.setLastName("Kowalski");
        existingUser.setIsActive(true);
    }

    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        @DisplayName("should register new user successfully")
        void shouldRegisterSuccessfully() {
            RegisterRequest request = new RegisterRequest("new@test.com", "Password123!", "Anna", "Nowak");

            when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
            when(passwordEncoder.encode("Password123!")).thenReturn("$2a$10$encoded");
            when(userRepository.save(any(AppUserEntity.class))).thenAnswer(inv -> {
                AppUserEntity u = inv.getArgument(0);
                u.setId(20L);
                return u;
            });
            when(userSettingsRepository.save(any(UserSettingsEntity.class))).thenReturn(new UserSettingsEntity());
            when(jwtService.generateAccessToken(any())).thenReturn("access-token");
            when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");

            AuthResponse response = authService.register(request);

            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getUser().getEmail()).isEqualTo("new@test.com");
            assertThat(response.getUser().getRole()).isEqualTo("USER");
            assertThat(response.getUser().getFirstName()).isEqualTo("Anna");
            verify(userSettingsRepository).save(any(UserSettingsEntity.class));
        }

        @Test
        @DisplayName("should throw on duplicate email")
        void shouldThrowOnDuplicateEmail() {
            // arrange
            RegisterRequest request = new RegisterRequest("user@test.com", "Password123!", null, null);
            when(userRepository.existsByEmail("user@test.com")).thenReturn(true);

            // act
            ResourceConflictException exception = assertThrows(ResourceConflictException.class,
                    () -> authService.register(request));

            // assert
            assertEquals("ex.auth.duplicate.email", exception.getCode());
            assertEquals("Registration failed: email already exists", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("login()")
    class LoginTests {

        @Test
        @DisplayName("should login with valid credentials")
        void shouldLoginSuccessfully() {
            LoginRequest request = new LoginRequest("user@test.com", "correctPassword");

            when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(existingUser));
            when(passwordEncoder.matches("correctPassword", "$2a$10$encodedPassword")).thenReturn(true);
            when(jwtService.generateAccessToken(existingUser)).thenReturn("access-tok");
            when(jwtService.generateRefreshToken(existingUser)).thenReturn("refresh-tok");

            AuthResponse response = authService.login(request);

            assertThat(response.getAccessToken()).isEqualTo("access-tok");
            assertThat(response.getUser().getId()).isEqualTo(10L);
            assertThat(response.getUser().getRole()).isEqualTo("USER");
        }

        @Test
        @DisplayName("should throw on wrong email")
        void shouldThrowOnWrongEmail() {
            // arrange
            LoginRequest request = new LoginRequest("nonexistent@test.com", "pass");
            when(userRepository.findByEmail("nonexistent@test.com")).thenReturn(Optional.empty());

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.login(request));

            // assert
            assertEquals("ex.auth.invalid.credentials", exception.getCode());
            assertEquals("Login failed: user not found", exception.getLogMessage());
        }

        @Test
        @DisplayName("should throw on wrong password")
        void shouldThrowOnWrongPassword() {
            // arrange
            LoginRequest request = new LoginRequest("user@test.com", "wrongPassword");
            when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(existingUser));
            when(passwordEncoder.matches("wrongPassword", "$2a$10$encodedPassword")).thenReturn(false);

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.login(request));

            // assert
            assertEquals("ex.auth.invalid.credentials", exception.getCode());
            assertEquals("Login failed: password mismatch", exception.getLogMessage());
        }

        @Test
        @DisplayName("should throw on inactive account")
        void shouldThrowOnInactiveAccount() {
            // arrange
            existingUser.setIsActive(false);
            LoginRequest request = new LoginRequest("user@test.com", "pass");
            when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(existingUser));

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.login(request));

            // assert
            assertEquals("ex.auth.account.deactivated", exception.getCode());
            assertEquals("Login blocked: account is inactive", exception.getLogMessage());
        }

        @Test
        @DisplayName("should block SYSTEM user from logging in")
        void shouldBlockSystemUser() {
            // arrange
            existingUser.setRole("SYSTEM");
            LoginRequest request = new LoginRequest("user@test.com", "pass");
            when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(existingUser));

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.login(request));

            // assert
            assertEquals("ex.auth.invalid.credentials", exception.getCode());
            assertEquals("Login blocked: SYSTEM role cannot use this endpoint", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("refresh()")
    class RefreshTests {

        @Test
        @DisplayName("should refresh with valid refresh token")
        void shouldRefreshSuccessfully() {
            when(jwtService.isTokenValid("valid-refresh")).thenReturn(true);
            when(jwtService.isRefreshToken("valid-refresh")).thenReturn(true);
            when(jwtService.extractUserId("valid-refresh")).thenReturn(10L);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(jwtService.generateAccessToken(existingUser)).thenReturn("new-access");
            when(jwtService.generateRefreshToken(existingUser)).thenReturn("new-refresh");

            AuthResponse response = authService.refresh("valid-refresh");

            assertThat(response.getAccessToken()).isEqualTo("new-access");
            assertThat(response.getRefreshToken()).isEqualTo("new-refresh");
        }

        @Test
        @DisplayName("should throw on invalid refresh token")
        void shouldThrowOnInvalidToken() {
            // arrange
            when(jwtService.isTokenValid("invalid")).thenReturn(false);

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.refresh("invalid"));

            // assert
            assertEquals("ex.auth.invalid.refresh.token", exception.getCode());
            assertEquals("Refresh failed: invalid or non-refresh token", exception.getLogMessage());
        }

        @Test
        @DisplayName("should throw when token is not a refresh token")
        void shouldThrowOnAccessTokenUsedAsRefresh() {
            // arrange
            when(jwtService.isTokenValid("access-token")).thenReturn(true);
            when(jwtService.isRefreshToken("access-token")).thenReturn(false);

            // act
            AuthenticationException exception = assertThrows(AuthenticationException.class,
                    () -> authService.refresh("access-token"));

            // assert
            assertEquals("ex.auth.invalid.refresh.token", exception.getCode());
            assertEquals("Refresh failed: invalid or non-refresh token", exception.getLogMessage());
        }
    }
}
