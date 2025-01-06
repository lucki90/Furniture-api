package pl.lucki.furniture_api.domain.component.veneer;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum VeneerModelEnum {
    BLACK_18("VeneerModelEnum.BLACK_18"),
    RED_18("VeneerModelEnum.RED_18"),
    WHITE_18("VeneerModelEnum.WHITE_18"),
    WHITE_16("VeneerModelEnum.WHITE_16"),
    BLACK_16("VeneerModelEnum.BLACK_16"),
    RED_16("VeneerModelEnum.RED_16"),
    ;

    private final String name;

    public static VeneerModelEnum getVeneerModelEnum(final String name) {
        return VeneerModelEnum.valueOf(name.toUpperCase());
    }
}
