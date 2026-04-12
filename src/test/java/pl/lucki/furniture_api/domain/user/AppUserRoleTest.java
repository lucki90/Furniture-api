package pl.lucki.furniture_api.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@DisplayName("AppUserRole")
class AppUserRoleTest {

    @Nested
    @DisplayName("fromValue")
    class FromValueTests {

        @Test
        void shouldParseUserRoleCaseInsensitively() {
            // act
            AppUserRole role = AppUserRole.fromValue("user");

            // assert
            assertThat(role).isEqualTo(AppUserRole.USER);
        }

        @Test
        void shouldTrimWhitespaceAroundRole() {
            // act
            AppUserRole role = AppUserRole.fromValue(" system ");

            // assert
            assertThat(role).isEqualTo(AppUserRole.SYSTEM);
        }

        @Test
        void shouldThrowWhenRoleIsBlank() {
            // act
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> AppUserRole.fromValue("   ")
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.user.role.invalid");
            assertThat(exception.getLogMessage()).isEqualTo("User role cannot be null or blank");
        }

        @Test
        void shouldThrowWhenRoleIsUnknown() {
            // act
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> AppUserRole.fromValue("admin")
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.user.role.invalid");
            assertThat(exception.getLogMessage()).contains("admin");
        }
    }
}
