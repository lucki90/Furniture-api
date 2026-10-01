package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Problem wykryty w narożniku: stabilny kod domenowy, waga i argumenty komunikatu.
 *
 * @param code      kod z {@link CornerIssueCodes}
 * @param severity  waga problemu
 * @param arguments argumenty komunikatu w stałej kolejności
 */
public record CornerIssue(String code, CornerIssueSeverity severity, Map<String, String> arguments) {

    public CornerIssue {
        arguments = Collections.unmodifiableMap(new LinkedHashMap<>(arguments));
    }

    public boolean isError() {
        return severity == CornerIssueSeverity.ERROR;
    }
}
