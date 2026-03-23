package pl.lucki.furniture_api.domain.component.drainer;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;

/**
 * System ociekacza dla szafki wiszącej z ociekaczem (UPPER_DRAINER).
 * Kompletny zestaw: ramki druciane na naczynia + tacka ociekacza + reling.
 * Dostępny w szerokościach: 400, 500, 600, 800, 900mm.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class DrainerSystemComponent extends ComponentDto {

    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}
