package pl.lucki.furniture_api.infrastructure.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogExecutionTimeAspect {

  private static final Logger logger = LoggerFactory.getLogger(LogExecutionTimeAspect.class);

  @Around("@annotation(logExecutionTime) || @within(logExecutionTime)")
  public Object logExecutionTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime) throws Throwable {
    long start = System.currentTimeMillis();
    try {
      return joinPoint.proceed();
    } finally {
      long elapsed = System.currentTimeMillis() - start;

      String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
      String methodName = joinPoint.getSignature().getName();
      String formattedTime = formatDuration(elapsed);

      logger.info("class={}|method={}|executionTime={}",
          className, methodName, formattedTime);
    }
  }

  private String formatDuration(long millis) {
    if (millis < 1000) {
      return millis + " ms";
    }

    long seconds = millis / 1000;
    long ms = millis % 1000;

    if (seconds < 60) {
      return String.format("%d s %d ms", seconds, ms);
    }

    long minutes = seconds / 60;
    long remainingSeconds = seconds % 60;

    return String.format("%d min %d s %d ms", minutes, remainingSeconds, ms);
  }

}
