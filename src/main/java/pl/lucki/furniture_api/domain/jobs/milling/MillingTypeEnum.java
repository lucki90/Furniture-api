package pl.lucki.furniture_api.domain.jobs.milling;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum MillingTypeEnum {
    GROOVE_FOR_HDF("MillingTypeEnum.GROOVE_FOR_HDF"),
    HINGE_MILLING("MillingTypeEnum.HINGE_MILLING");

    private final String type;

}
