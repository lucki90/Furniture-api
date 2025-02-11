package pl.lucki.furniture_api.domain.component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ComponentCategoryEnum {
    HINGE("ComponentCategoryEnum.HINGE"),
    SHELF_SUPPORT("ComponentCategoryEnum.SHELF_SUPPORT"),
    DRAWER("ComponentCategoryEnum.DRAWER"),
    VENEER("ComponentCategoryEnum.VENEER"),
    SHEET_WASTE("ComponentCategoryEnum.SHEET_WASTE"),
    HANGER("ComponentCategoryEnum.HANGER"),
    FEET("ComponentCategoryEnum.FEET"),
    OPENING("ComponentCategoryEnum.OPENING"),
    LIFT("ComponentCategoryEnum.LIFT");

    private final String key;

}
