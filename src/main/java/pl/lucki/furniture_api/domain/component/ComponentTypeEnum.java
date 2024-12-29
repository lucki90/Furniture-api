package pl.lucki.furniture_api.domain.component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ComponentTypeEnum {
    HINGE("ComponentTypeEnum.HINGE"),
    SHELF_SUPPORT("ComponentTypeEnum.SHELF_SUPPORT"),
    DRAWER("ComponentTypeEnum.DRAWER"),
    LIFT("ComponentTypeEnum.LIFT");

    private final String translationKey;

}
