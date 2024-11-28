package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ComponentNameEnum {
    HINGE("Zawias"),
    SHELF_SUPPORT("Podpórka pod półkę"),
    ANTARO_DRAWER("Komplet do szaflady ANTARO");

    private final String name;

}
