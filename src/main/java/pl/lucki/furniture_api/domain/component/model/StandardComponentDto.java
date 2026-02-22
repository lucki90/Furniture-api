package pl.lucki.furniture_api.domain.component.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

/**
 * Standardowy komponent bez dodatkowych pól. Używany dla prostych komponentów jak śruby łączeniowe, uchwyty mocujące
 * itp.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class StandardComponentDto extends ComponentDto {

    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}
