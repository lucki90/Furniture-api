package pl.lucki.furniture_api.domain.component.hinge;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum HingeTypeEnum {

    GTV_STANDARD_QUIET("HingeTypeEnum.GTV_STANDARD_QUIET"),
    BLUM_STANDARD_QUIET("HingeTypeEnum.BLUM_STANDARD_QUIET");

    private final String name;
}

