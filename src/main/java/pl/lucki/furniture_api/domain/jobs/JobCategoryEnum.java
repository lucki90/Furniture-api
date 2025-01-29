package pl.lucki.furniture_api.domain.jobs;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum JobCategoryEnum {
    BOARD_CUTTING("JobCategoryEnum.BOARD_CUTTING"),
    MILLING("JobCategoryEnum.MILLING");

    private final String category;
}
