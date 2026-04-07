package pl.lucki.furniture_api.infrastructure.aspect;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.test.util.ReflectionTestUtils;

class LogExecutionTimeAspectTest {

    private Logger aspectLogger;
    private Level previousLevel;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        aspectLogger = (Logger) LoggerFactory.getLogger(LogExecutionTimeAspect.class);
        previousLevel = aspectLogger.getLevel();
        aspectLogger.setLevel(Level.DEBUG);

        logAppender = new ListAppender<>();
        logAppender.start();
        aspectLogger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        aspectLogger.detachAppender(logAppender);
        aspectLogger.setLevel(previousLevel);
    }

    @Nested
    class MethodLevelLogging {

        @Test
        void shouldMaskAnnotatedArgumentWhenLoggingArgs() {
            // arrange
            MethodLevelService service = createProxy(new MethodLevelService());

            // act
            service.login("john", "secret123");
            service.login("anna", "topsecret");

            // assert
            assertThat(findStartMessage())
                    .contains("username=john")
                    .contains("password=***")
                    .doesNotContain("secret123");
        }

        @Test
        void shouldHandlePrimitiveArrayWithoutClassCastError() {
            // arrange
            MethodLevelService service = createProxy(new MethodLevelService());

            // act
            int result = service.sum(new int[]{2, 3});

            // assert
            assertThat(result).isEqualTo(5);
            assertThat(findStartMessage())
                    .contains("values=[2, 3]");
            assertThat(findStatusOkMessage())
                    .contains("class=MethodLevelService")
                    .contains("method=sum");
        }

        @Test
        void shouldLogWarnForSlowExecutionWhenMethodThresholdIsExceeded() {
            // arrange
            MethodLevelService service = createProxy(new MethodLevelService());

            // act
            service.slowMethod();

            // assert
            ILoggingEvent slowEvent = logAppender.list.stream()
                    .filter(event -> event.getFormattedMessage().startsWith("SLOW_EXECUTION|"))
                    .findFirst()
                    .orElseThrow();

            assertThat(slowEvent.getLevel()).isEqualTo(Level.WARN);
            assertThat(slowEvent.getFormattedMessage()).contains("method=slowMethod");
        }

        @Test
        void shouldUseGlobalSlowThresholdWhenAnnotationDoesNotOverrideIt() {
            // arrange
            MethodLevelService service = createProxy(new MethodLevelService(), 0L);

            // act
            service.defaultSlowMethod();

            // assert
            ILoggingEvent slowEvent = logAppender.list.stream()
                    .filter(event -> event.getFormattedMessage().startsWith("SLOW_EXECUTION|"))
                    .findFirst()
                    .orElseThrow();

            assertThat(slowEvent.getFormattedMessage()).contains("method=defaultSlowMethod");
        }

        @Test
        void shouldLogTruncatedResultWhenEnabled() {
            // arrange
            MethodLevelService service = createProxy(new MethodLevelService());

            // act
            String result = service.longResult();

            // assert
            assertThat(result).hasSizeGreaterThan(200);
            assertThat(findEndMessage())
                    .contains("method=longResult")
                    .contains("result=")
                    .contains("...");
        }
    }

    @Nested
    class ClassLevelLogging {

        @Test
        void shouldApplyClassAnnotationWhenMethodHasNoOwnAnnotation() {
            // arrange
            ClassLevelService service = createProxy(new ClassLevelService());

            // act
            String value = service.fetch();

            // assert
            assertThat(value).isEqualTo("ok");
            assertThat(findStatusOkMessage())
                    .contains("class=ClassLevelService")
                    .contains("method=fetch");
        }
    }

    private <T> T createProxy(T target) {
        return createProxy(target, 5000L);
    }

    private <T> T createProxy(T target, long defaultSlowExecutionThresholdMs) {
        LogExecutionTimeAspect aspect = new LogExecutionTimeAspect();
        ReflectionTestUtils.setField(aspect, "defaultSlowExecutionThresholdMs", defaultSlowExecutionThresholdMs);

        AspectJProxyFactory proxyFactory = new AspectJProxyFactory(target);
        proxyFactory.addAspect(aspect);
        return proxyFactory.getProxy();
    }

    private String findStartMessage() {
        return logAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .filter(message -> message.startsWith("START|"))
                .findFirst()
                .orElseThrow();
    }

    private String findStatusOkMessage() {
        return logAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .filter(message -> message.contains("status=OK"))
                .findFirst()
                .orElseThrow();
    }

    private String findEndMessage() {
        return logAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .filter(message -> message.startsWith("END|"))
                .findFirst()
                .orElseThrow();
    }

    static class MethodLevelService {

        @LogExecutionTime(logArgs = true)
        void login(String username, @LogMasked String password) {
            if (username == null || password == null) {
                throw new IllegalArgumentException("Credentials cannot be null");
            }
        }

        @LogExecutionTime(logArgs = true)
        int sum(int[] values) {
            return values[0] + values[1];
        }

        @LogExecutionTime(slowThresholdMs = 0)
        void slowMethod() {
            spinWaitForAtLeastOneMillisecond();
        }

        @LogExecutionTime
        void defaultSlowMethod() {
            spinWaitForAtLeastOneMillisecond();
        }

        @LogExecutionTime(logResult = true)
        String longResult() {
            return "x".repeat(250);
        }

        private void spinWaitForAtLeastOneMillisecond() {
            long start = System.nanoTime();
            while (System.nanoTime() - start < 1_500_000L) {
                Thread.onSpinWait();
            }
        }
    }

    @LogExecutionTime
    static class ClassLevelService {

        String fetch() {
            return "ok";
        }
    }
}


