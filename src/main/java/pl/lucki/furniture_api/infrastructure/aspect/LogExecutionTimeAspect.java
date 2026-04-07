package pl.lucki.furniture_api.infrastructure.aspect;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Aspekt logujący czas wykonania metod oznaczonych @LogExecutionTime. Obsługuje adnotację zarówno na metodzie jak i na
 * klasie.
 */
@Aspect
@Component
@Slf4j
@SuppressWarnings("unused")
public class LogExecutionTimeAspect {

    private static final int MAX_ARG_LENGTH = 200;
    private static final int MAX_RESULT_LENGTH = 200;
    private static final long NANOS_IN_MILLI = 1_000_000L;
    private static final String MASKED_VALUE = "***";

    @Value("${app.logging.execution.slow-threshold-ms:5000}")
    private long defaultSlowExecutionThresholdMs;

    @Around("@annotation(logExecutionTime)")
    @SuppressWarnings("unused")
    public Object logMethodExecutionTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime)
            throws Throwable {
        return executeWithLogging(joinPoint, logExecutionTime);
    }

    @Around("@within(logExecutionTime) && !@annotation(pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime)")
    @SuppressWarnings("unused")
    public Object logClassExecutionTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime)
            throws Throwable {
        return executeWithLogging(joinPoint, logExecutionTime);
    }

    private Object executeWithLogging(ProceedingJoinPoint joinPoint, LogExecutionTime annotation) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        // Logowanie argumentów przed wykonaniem (jeśli włączone)
        if (annotation.logArgs() && log.isDebugEnabled()) {
            String args = formatArguments(joinPoint);
            log.debug("START|class={}|method={}|args={}", className, methodName, args);
        }

        long startNanos = System.nanoTime();
        Object result = null;
        boolean success = true;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            success = false;
            throw ex;
        } finally {
            long elapsed = (System.nanoTime() - startNanos) / NANOS_IN_MILLI;

            // Sprawdź próg czasowy
            if (elapsed >= annotation.thresholdMs()) {
                String formattedTime = formatDuration(elapsed);

                if (annotation.logResult() && success && log.isDebugEnabled()) {
                    String resultStr = formatResult(result);
                    log.debug("END|class={}|method={}|executionTime={}|result={}",
                            className, methodName, formattedTime, resultStr);
                } else {
                    // Standardowy log INFO z czasem wykonania
                    String status = success ? "OK" : "ERROR";
                    log.info("class={}|method={}|executionTime={}|status={}",
                            className, methodName, formattedTime, status);
                }

                // Ostrzeżenie dla długich wykonań (> 5 sekund)
                if (elapsed > resolveSlowExecutionThreshold(annotation)) {
                    log.warn("SLOW_EXECUTION|class={}|method={}|executionTime={}",
                            className, methodName, formattedTime);
                }
            }
        }
    }

    private long resolveSlowExecutionThreshold(LogExecutionTime annotation) {
        return annotation.slowThresholdMs() >= 0 ? annotation.slowThresholdMs() : defaultSlowExecutionThresholdMs;
    }

    private String formatArguments(ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Annotation[][] parameterAnnotations = signature.getMethod().getParameterAnnotations();
            Object[] args = joinPoint.getArgs();

            if (args == null || args.length == 0) {
                return "[]";
            }

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                String paramName = paramNames != null && i < paramNames.length ? paramNames[i] : "arg" + i;
                String argValue = isMaskedParameter(parameterAnnotations, i)
                        ? MASKED_VALUE
                        : truncate(safeToString(args[i]), MAX_ARG_LENGTH);
                sb.append(paramName).append("=").append(argValue);
            }
            sb.append("]");
            return sb.toString();
        } catch (Exception e) {
            return "[error formatting args]";
        }
    }

    private boolean isMaskedParameter(Annotation[][] parameterAnnotations, int index) {
        if (parameterAnnotations == null || index >= parameterAnnotations.length) {
            return false;
        }
        for (Annotation annotation : parameterAnnotations[index]) {
            if (annotation.annotationType() == LogMasked.class) {
                return true;
            }
        }
        return false;
    }

    private String formatResult(Object result) {
        if (result == null) {
            return "null";
        }
        return truncate(safeToString(result), MAX_RESULT_LENGTH);
    }

    private String safeToString(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            if (obj.getClass().isArray()) {
                return formatArray(obj);
            }
            return obj.toString();
        } catch (Exception e) {
            return obj.getClass().getSimpleName() + "@" + System.identityHashCode(obj);
        }
    }

    private String formatArray(Object array) {
        if (array instanceof Object[] objectArray) {
            return Arrays.deepToString(objectArray);
        }
        if (array instanceof int[] intArray) {
            return Arrays.toString(intArray);
        }
        if (array instanceof long[] longArray) {
            return Arrays.toString(longArray);
        }
        if (array instanceof short[] shortArray) {
            return Arrays.toString(shortArray);
        }
        if (array instanceof byte[] byteArray) {
            return Arrays.toString(byteArray);
        }
        if (array instanceof float[] floatArray) {
            return Arrays.toString(floatArray);
        }
        if (array instanceof double[] doubleArray) {
            return Arrays.toString(doubleArray);
        }
        if (array instanceof char[] charArray) {
            return Arrays.toString(charArray);
        }
        if (array instanceof boolean[] booleanArray) {
            return Arrays.toString(booleanArray);
        }
        return "[unsupported-array]";
    }

    private String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }

    private String formatDuration(long millis) {
        if (millis < 1000) {
            return millis + "ms";
        }

        long seconds = millis / 1000;
        long ms = millis % 1000;

        if (seconds < 60) {
            return String.format("%ds %dms", seconds, ms);
        }

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        return String.format("%dm %ds %dms", minutes, remainingSeconds, ms);
    }
}
