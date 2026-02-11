package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing different wall types in a kitchen project.
 */
@AllArgsConstructor
@Getter
public enum WallTypeEnum {
    MAIN("Main wall", true),
    LEFT("Left wall", true),
    RIGHT("Right wall", true),
    CORNER_LEFT("Left corner", true),
    CORNER_RIGHT("Right corner", true),
    ISLAND("Kitchen island", false);

    private final String description;
    private final boolean isWallMounted; // czy można wieszać szafki górne
}
