package pl.lucki.furniture_api.domain.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Map;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.grain.GrainAxis;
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
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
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
            .thenComparing(BoardDto::getLShapeCutoutLengthAMm, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(BoardDto::getLShapeCutoutLengthBMm, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparingInt(BoardDto::getVeneerX)
            .thenComparingInt(BoardDto::getVeneerY)
            .thenComparing(BoardDto::getBoardName, Comparator.nullsFirst(Comparator.naturalOrder()));

    @EqualsAndHashCode.Exclude
    @Builder.Default
    private int quantity = 0;

    @EqualsAndHashCode.Include
    private int sideX;
    @EqualsAndHashCode.Include
    private int sideY;
    @EqualsAndHashCode.Include
    private int boardThickness;
    @EqualsAndHashCode.Include
    private int veneerX;
    @EqualsAndHashCode.Include
    private int veneerY;
    @EqualsAndHashCode.Include
    private String boardName;
    @EqualsAndHashCode.Include
    private String color;
    @EqualsAndHashCode.Include
    private String veneerColor;
    @EqualsAndHashCode.Include
    private String material;
    @EqualsAndHashCode.Include
    private boolean varnished;
    private PriceEntryDto priceEntry;
    private String translationKey;
    @EqualsAndHashCode.Exclude
    private String boardNameLabel;
    @EqualsAndHashCode.Exclude
    private String veneerEdgeLabel;

    @EqualsAndHashCode.Exclude
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    /**
     * Iteracja 4 [A2 opcja C] — wymiary wycięcia CNC dla płyt L-shape (wieniec/półka szafki narożnej Type A).
     *
     * <p>Gdy ustawione (oba pola &gt; 0), płyta jest L-shape: pełny prostokąt {@code sideX × sideY}
     * z prostokątnym wycięciem CNC w jednym rogu o wymiarach
     * {@code lShapeCutoutLengthAMm × lShapeCutoutLengthBMm}.</p>
     *
     * <p>Geometria zgodna z książką Wasiak v.2.3 str. 173 (sekcja 7):</p>
     * <pre>
     *   Pełna płyta:  A × B  (np. 842 × 712)
     *   Wycięcie:     A2 × B2  (np. 350 × 202) — w jednym z rogów (wewnętrzny narożnik szafki L)
     * </pre>
     *
     * <p>These fields participate in equals/hashCode and BOM sorting, because two boards with the same
     * {@code sideX x sideY} but a different CNC cutout must not be merged for production.</p>
     *
     * <p>Iteration 5b also added Excel/BOM auto-remarks that show the cutout dimensions.</p>
     */
    @EqualsAndHashCode.Include
    private Integer lShapeCutoutLengthAMm;
    @EqualsAndHashCode.Include
    private Integer lShapeCutoutLengthBMm;

    /**
     * Wiercenie puszek zawiasów w jednej sztuce frontu, ustawiane przy doborze zawiasów
     * ({@code ComponentService}); {@code null} dla płyt bez zawiasów. Źródło uwag produkcyjnych w BOM i Excelu.
     *
     * <p>{@code hingeEdgeLengthMm} to długość krawędzi z puszkami: wysokość frontu ({@code sideX}) dla drzwi,
     * szerokość ({@code sideY}) dla klapy podnoszonej na klasycznych zawiasach. Pola nie biorą udziału w łączeniu
     * płyt — w jednej szafce identyczne fronty mają te same zawiasy, a wiersze zamówienia rozdziela uwaga.</p>
     */
    @EqualsAndHashCode.Exclude
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer hingeCountPerPiece;

    /**
     * Numer segmentu szafki segmentowej (od góry), do którego należy front klapy — okucia (podnośnik, zawiasy) dobiera
     * się wtedy według ustawień segmentu. {@code null} dla pozostałych płyt. Bierze udział w łączeniu płyt, żeby
     * fronty różnych segmentów nie zlewały się przed doborem okuć.
     */
    @EqualsAndHashCode.Include
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer segmentIndex;
    @EqualsAndHashCode.Exclude
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer hingeEdgeLengthMm;

    /**
     * Kierunek słoja formatki według ustawień użytkownika i projektu, nadawany przez {@code BoardService}.
     * Rozkrój układa wymiar wzdłuż słoja na długiej osi arkusza, a zamówienie płyt podaje go jako długość.
     * {@code null} (płyta spoza kalkulacji szafki) — kierunek domyślny grupy płyty.
     */
    @EqualsAndHashCode.Exclude
    private GrainAxis grainAxis;

    /**
     * Validates board dimensions and throws exception if invalid.
     *
     * @throws BoardServiceException if any dimension is invalid
     */
    public void validateDimensions() {
        if (sideX <= 0) {
            throw new BoardServiceException(
                    "ex.validation.board.side.x.positive",
                    "Board sideX must be positive, was: " + sideX,
                    Map.of("sideX", String.valueOf(sideX)));
        }
        if (sideY <= 0) {
            throw new BoardServiceException(
                    "ex.validation.board.side.y.positive",
                    "Board sideY must be positive, was: " + sideY,
                    Map.of("sideY", String.valueOf(sideY)));
        }
        if (boardThickness <= 0) {
            throw new BoardServiceException(
                    "ex.validation.board.thickness.positive",
                    "Board thickness must be positive, was: " + boardThickness,
                    Map.of("thickness", String.valueOf(boardThickness)));
        }
        if (veneerX < 0 || veneerX > MAX_VENEER_COUNT) {
            throw new BoardServiceException(
                    "ex.validation.board.veneer.x.range",
                    "veneerX must be between 0 and " + MAX_VENEER_COUNT + ", was: " + veneerX,
                    Map.of("veneerX", String.valueOf(veneerX), "maxVeneer", String.valueOf(MAX_VENEER_COUNT)));
        }
        if (veneerY < 0 || veneerY > MAX_VENEER_COUNT) {
            throw new BoardServiceException(
                    "ex.validation.board.veneer.y.range",
                    "veneerY must be between 0 and " + MAX_VENEER_COUNT + ", was: " + veneerY,
                    Map.of("veneerY", String.valueOf(veneerY), "maxVeneer", String.valueOf(MAX_VENEER_COUNT)));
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
