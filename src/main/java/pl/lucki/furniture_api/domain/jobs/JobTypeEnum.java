package pl.lucki.furniture_api.domain.jobs;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum JobTypeEnum {
    BOARD_CUTTING("JobTypeEnum.BOARD_CUTTING");

    private final String translationKey;
}
