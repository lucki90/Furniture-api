package pl.lucki.furniture_api.domain.component.veneer;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum VeneerModelEnum {
    WHITE_18("VeneerModelEnum.WHITE_18"),
    WHITE_16("VeneerModelEnum.WHITE_16");

    private final String name;

    public static VeneerModelEnum getVeneerModelEnum(final String name) {
        return VeneerModelEnum.valueOf(name.toUpperCase());
    }
}
