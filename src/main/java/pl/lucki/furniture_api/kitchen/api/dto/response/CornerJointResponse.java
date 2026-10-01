package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;

/**
 * Zapisane ustawienie połączenia blatów w narożniku (konfiguracja blatu ściany bocznej), zwracane przy odczycie
 * projektu. Wartości puste oznaczają ustawienia domyślne.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CornerJointResponse {

    private CornerJointType type;

    private CornerPassThrough passThrough;
}
