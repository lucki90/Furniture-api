package pl.lucki.furniture_api.domain.component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ComponentTypeEnum {
    HINGE("Zawias"),
    SHELF_SUPPORT("Podpórka pod półkę"),
    DRAWER("Komplet do szaflady"),
    LIFT("Podnośnik");

    private final String name;

}
