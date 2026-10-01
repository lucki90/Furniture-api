package pl.lucki.furniture_api.kitchen.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;

/**
 * Połączenie blatów w narożniku, zapisane w konfiguracji blatu ściany bocznej (LEFT/RIGHT) — każda ma najwyżej jeden
 * narożnik. Brak wartości oznacza ustawienia domyślne ({@code CornerJointConfigResolver}).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CornerJointRequest {

    /**
     * Sposób łączenia blatów; brak — łyżwa.
     */
    private CornerJointType type;

    /**
     * Który blat przechodzi przez narożnik; brak — reguła ({@link CornerPassThrough#AUTO}).
     */
    private CornerPassThrough passThrough;
}
