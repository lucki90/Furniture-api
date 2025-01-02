package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CuttingTypeEnum {
    NORMAL_LESS_THAN_20("CuttingTypeEnum.NORMAL_LESS_THAN_20"),
    NORMAL_MORE_THAN_20("CuttingTypeEnum.NORMAL_MORE_THAN_20");

    private final String type;

    public static CuttingTypeEnum getByBoardThickness(final int thickness) {
        return thickness <= 20 ? NORMAL_LESS_THAN_20 : NORMAL_MORE_THAN_20;
    }
}
