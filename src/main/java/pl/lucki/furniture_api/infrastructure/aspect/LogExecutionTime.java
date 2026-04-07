package pl.lucki.furniture_api.infrastructure.aspect;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adnotacja do logowania czasu wykonania metody lub wszystkich metod w klasie. Można ustawić próg czasowy, poniżej
 * którego logi nie będą generowane.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface LogExecutionTime {

    /**
     * Minimalna liczba milisekund, od której logujemy czas wykonania. Domyślnie 0 = loguj zawsze.
     */
    long thresholdMs() default 0;

    /**
     * Czy logować argumenty metody (może być obszerne dla dużych obiektów). Parametry oznaczone @LogMasked są
     * maskowane. Domyślnie false.
     */
    boolean logArgs() default false;

    /**
     * Czy logować wartość zwracaną (może być obszerne dla dużych obiektów). Domyślnie false.
     */
    boolean logResult() default false;

    /**
     * Próg wolnego wykonania (WARN) w ms. Wartość ujemna oznacza użycie wartości globalnej.
     */
    @SuppressWarnings("unused")
    long slowThresholdMs() default -1;
}
