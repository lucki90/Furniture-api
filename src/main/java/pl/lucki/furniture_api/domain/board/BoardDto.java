package pl.lucki.furniture_api.domain.board;

import java.math.BigDecimal;
import java.util.Comparator;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

/**
 * Data Transfer Object representing a board (piece of material) in furniture manufacturing.
 *
 * <p>Each board has dimensions (sideX, sideY, thickness), material properties,
 * veneer specifications, and pricing information.</p>
 *
 * <p>Dimension constraints:</p>
 * <ul>
 *   <li>sideX, sideY must be positive (greater than 0)</li>
 *   <li>boardThickness must be positive (greater than 0)</li>
 *   <li>veneerX, veneerY must be in range 0-2</li>
 * </ul>
 */
@Data
@EqualsAndHashCode
@Builder(toBuilder = true)
public class BoardDto implements Comparable<BoardDto> {

    /**
     * Maximum allowed veneer count per edge
     */
    private static final int MAX_VENEER_COUNT = 2;

    private static final Comparator<BoardDto> COMPARATOR = Comparator
            .comparing(BoardDto::getMaterial, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparingInt(BoardDto::getBoardThickness)
            .thenComparing(BoardDto::isVarnished)
            .thenComparing(BoardDto::getColor, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(BoardDto::getVeneerColor, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparingInt(BoardDto::getSideX)
            .thenComparingInt(BoardDto::getSideY)
            .thenComparingInt(BoardDto::getVeneerX)
            .thenComparingInt(BoardDto::getVeneerY)
            .thenComparing(BoardDto::getBoardName, Comparator.nullsFirst(Comparator.naturalOrder()));

    @EqualsAndHashCode.Exclude
    @Builder.Default
    private int quantity = 0;

    private int sideX;
    private int sideY;
    private int boardThickness;
    private int veneerX;
    private int veneerY;
    private String boardName;
    private String color;
    private String veneerColor;
    private String material;
    private boolean varnished;
    private PriceEntryDto priceEntry;
    private String translationKey;

    @EqualsAndHashCode.Exclude
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    /**
     * Validates board dimensions and throws exception if invalid.
     *
     * @throws IllegalArgumentException if any dimension is invalid
     */
    public void validateDimensions() {
        if (sideX <= 0) {
            throw new IllegalArgumentException("Board sideX must be positive, was: " + sideX);
        }
        if (sideY <= 0) {
            throw new IllegalArgumentException("Board sideY must be positive, was: " + sideY);
        }
        if (boardThickness <= 0) {
            throw new IllegalArgumentException("Board thickness must be positive, was: " + boardThickness);
        }
        if (veneerX < 0 || veneerX > MAX_VENEER_COUNT) {
            throw new IllegalArgumentException(
                    "veneerX must be between 0 and " + MAX_VENEER_COUNT + ", was: " + veneerX);
        }
        if (veneerY < 0 || veneerY > MAX_VENEER_COUNT) {
            throw new IllegalArgumentException(
                    "veneerY must be between 0 and " + MAX_VENEER_COUNT + ", was: " + veneerY);
        }
    }

    /**
     * Checks if board dimensions are valid without throwing exception.
     *
     * @return true if all dimensions are valid
     */
    public boolean hasValidDimensions() {
        return sideX > 0
                && sideY > 0
                && boardThickness > 0
                && veneerX >= 0 && veneerX <= MAX_VENEER_COUNT
                && veneerY >= 0 && veneerY <= MAX_VENEER_COUNT;
    }

    public BoardDto copy() {
        return this.toBuilder().build();
    }

    @Override
    public int compareTo(BoardDto other) {
        if (other == null) {
            return 1;
        }
        return COMPARATOR.compare(this, other);
    }
}
