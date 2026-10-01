package pl.lucki.furniture_api.infrastructure.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.infrastructure.exception.SecurityErrorResponseWriter;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        classes = SecurityErrorHandlingTest.TestApplication.class)
@AutoConfigureMockMvc(addFilters = true)
class SecurityErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    static Stream<org.junit.jupiter.params.provider.Arguments> securityErrorCases() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        "/secured/test",
                        null,
                        401,
                        "AUTHENTICATION_ERROR",
                        "ex.authentication.required"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "/secured/test",
                        authorizationHeader("Bearer invalid-token"),
                        401,
                        "AUTHENTICATION_ERROR",
                        "ex.authentication.required"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "/admin/test",
                        user("test-user").roles("USER"),
                        403,
                        "ACCESS_DENIED",
                        "ex.access.denied"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "/admin/materials/options/materials",
                        user("test-user").roles("USER"),
                        403,
                        "ACCESS_DENIED",
                        "ex.access.denied"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "/admin/materials/board-variants",
                        user("test-user").roles("USER"),
                        403,
                        "ACCESS_DENIED",
                        "ex.access.denied"));
    }

    private static RequestPostProcessor authorizationHeader(String value) {
        return request -> {
            request.addHeader("Authorization", value);
            return request;
        };
    }

    @TestConfiguration
    static class SecurityTestConfig {

        @Bean
        JwtService jwtService() {
            return org.mockito.Mockito.mock(JwtService.class);
        }

        @Bean
        JwtAuthFilter jwtAuthFilter(JwtService jwtService) {
            return new JwtAuthFilter(jwtService);
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            JpaRepositoriesAutoConfiguration.class,
            LiquibaseAutoConfiguration.class
    })
    @Import({
            SecurityConfig.class,
            RestAuthenticationEntryPoint.class,
            RestAccessDeniedHandler.class,
            SecurityErrorResponseWriter.class,
            SecurityTestConfig.class,
            TestController.class
    })
    static class TestApplication {

    }

    @RestController
    static class TestController {

        @GetMapping("/secured/test")
        String securedEndpoint() {
            return "ok";
        }

        @GetMapping("/admin/test")
        String adminEndpoint() {
            return "ok";
        }

        @GetMapping("/admin/materials/options/materials")
        String legacyAdminMaterialOptionsEndpoint() {
            return "ok";
        }

        @GetMapping("/admin/materials/board-variants")
        String adminBoardVariantsEndpoint() {
            return "ok";
        }

        @PostMapping("/admin/materials/board-variants")
        String createAdminBoardVariantEndpoint() {
            return "ok";
        }

        @GetMapping("/materials/options/materials")
        String materialOptionsEndpoint() {
            return "ok";
        }
    }

    @Nested
    class ResponseContract {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.infrastructure.security.SecurityErrorHandlingTest#securityErrorCases")
        void shouldReturnContractErrorResponseForSecurityFailures(
                String endpoint,
                RequestPostProcessor requestPostProcessor,
                int expectedStatus,
                String expectedTitle,
                String expectedCode) throws Exception {
            // arrange
            MockHttpServletRequestBuilder requestBuilder = get(endpoint);
            if (requestPostProcessor != null) {
                requestBuilder.with(requestPostProcessor);
            }

            // act / assert
            mockMvc.perform(requestBuilder)
                    .andExpect(status().is(expectedStatus))
                    .andExpect(jsonPath("$.title").value(expectedTitle))
                    .andExpect(jsonPath("$.status").value(expectedStatus))
                    .andExpect(jsonPath("$.path").value(endpoint))
                    .andExpect(jsonPath("$.code").value(expectedCode))
                    .andExpect(jsonPath("$.errorId").isString())
                    .andExpect(jsonPath("$.timestamp").isString())
                    .andExpect(jsonPath("$.errors").doesNotExist())
                    .andExpect(jsonPath("$.arguments").doesNotExist());
        }
    }

    @Nested
    class MaterialEndpointAccessRules {

        @Test
        void shouldAllowAuthenticatedUserToReadMaterialOptions() throws Exception {
            mockMvc.perform(get("/materials/options/materials")
                            .with(user("test-user").roles("USER")))
                    .andExpect(status().isOk());
        }

        @Test
        void shouldAllowAdminToUseAdminMaterialCrud() throws Exception {
            mockMvc.perform(post("/admin/materials/board-variants")
                            .with(user("admin-user").roles("ADMIN")))
                    .andExpect(status().isOk());
        }
    }
}

