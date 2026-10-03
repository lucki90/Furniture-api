package pl.lucki.furniture_api.domain.board.front;

import java.util.function.Supplier;
import pl.lucki.furniture_api.domain.board.drawer.DrawerFrontAndBoardsStrategyChooser;
import pl.lucki.furniture_api.domain.board.front.strategy.CargoDrawersFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.CornerBifoldFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.CornerBlindPanelFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.CornerTwoDoorsFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.FridgeTwoDoorsStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.NoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.OneInternalFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.SinkDrawerFrontStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.SinkOneDoorFrontStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.SinkTwoDoorsStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.TwoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.UpwardsFrontStrategy;

/**
 * Enumeration of available front types for cabinets.
 *
 * <p>Each front type is associated with a specific calculation strategy that determines
 * how front boards (doors, drawer fronts) are calculated for the cabinet.</p>
 *
 * <p>Available front types:</p>
 * <ul>
 *   <li>{@link #OPEN} - Cabinet with no doors or fronts (open shelving)</li>
 *   <li>{@link #ONE_DOOR} - Cabinet with a single hinged door</li>
 *   <li>{@link #TWO_DOORS} - Cabinet with two hinged doors (split vertically)</li>
 *   <li>{@link #UPWARDS} - Cabinet with an upward-opening lid (lift-up mechanism)</li>
 *   <li>{@link #DOWNWARDS} - Drop-down flap; only in a tall cabinet DOOR segment</li>
 *   <li>{@link #DRAWER} - Cabinet with drawer fronts (no hinged doors)</li>
 *   <li>{@link #SINK_ONE_DOOR} - Sink cabinet: apron + single door (apron enabled)</li>
 *   <li>{@link #SINK_TWO_DOORS} - Sink cabinet: apron + two doors (apron enabled)</li>
 *   <li>{@link #SINK_DRAWER} - Sink cabinet: apron + drawer front (apron enabled)</li>
 *   <li>{@link #CARGO_DRAWERS} - Cargo cabinet: one full-height front + internal drawers</li>
 *   <li>{@link #CORNER_BIFOLD} - L-shaped corner cabinet: bifold (harmonijka) door on one arm</li>
 *   <li>{@link #CORNER_BLIND} - Blind corner cabinet: active front + blind panel</li>
 *   <li>{@link #FRIDGE_TWO_DOORS} - Built-in fridge: upper (fridge) + lower (freezer) fronts</li>
 * </ul>
 *
 * @see FrontCalcInterface
 */
public enum FrontTypeEnum {

    /**
     * Open cabinet without doors or fronts. Used for open shelving units where no front boards are needed.
     */
    OPEN(NoFrontCalcStrategy::new),

    /**
     * Cabinet with a single hinged door covering the entire front. The door is hinged on one side (left or right).
     */
    ONE_DOOR(OneInternalFrontCalcStrategy::new),

    /**
     * Cabinet with two hinged doors split vertically in the middle. Each door covers half of the front width.
     */
    TWO_DOORS(TwoFrontCalcStrategy::new),

    /**
     * Cabinet with an upward-opening lid using lift-up mechanism. Common for wall cabinets above the work surface.
     */
    UPWARDS(UpwardsFrontStrategy::new),

    /**
     * Klapa opadająca (otwierana w dół) — wyłącznie w segmencie drzwi słupka; jako front całej szafki odrzuca ją
     * {@code CabinetRequestValidator}. Geometria frontu jak klapy do góry (jedna płyta), okucia dobiera
     * {@code ComponentService}: siłowniki odwrócone GTV i zawiasy na dolnej krawędzi.
     */
    DOWNWARDS(UpwardsFrontStrategy::new),

    /**
     * Cabinet with drawer fronts instead of hinged doors. Requires a DrawerRequest with drawer configuration.
     */
    DRAWER(DrawerFrontAndBoardsStrategyChooser::new),

    /**
     * Cargo cabinet with one full-height outer front and internal drawers calculated by the drawer pipeline.
     */
    CARGO_DRAWERS(CargoDrawersFrontCalcStrategy::new),

    /**
     * Sink cabinet with apron + single door. The apron (false front) sits above the door. Use when
     * sinkApronEnabled=true and sinkFrontType=ONE_DOOR.
     */
    SINK_ONE_DOOR(SinkOneDoorFrontStrategy::new),

    /**
     * Sink cabinet with apron + two doors. The apron spans the full width above both doors. Use when
     * sinkApronEnabled=true and sinkFrontType=TWO_DOORS.
     */
    SINK_TWO_DOORS(SinkTwoDoorsStrategy::new),

    /**
     * Sink cabinet with apron + drawer front. The apron sits above the drawer front. Use when sinkApronEnabled=true and
     * sinkFrontType=DRAWER.
     */
    SINK_DRAWER(SinkDrawerFrontStrategy::new),

    /**
     * L-shaped corner cabinet (Type A) with bifold (harmonijka) door on one arm. Creates 2 front panels, each =
     * singleFrontWidth / 2. Use when cornerOpeningType=BIFOLD.
     */
    CORNER_BIFOLD(CornerBifoldFrontCalcStrategy::new),

    /**
     * Iter.5a [A6] (2026-05-28) — L-shaped corner cabinet (Type A) with two RÓŻNE drzwi (jedna na każde ramię). Formuła
     * per ramię z książki Wasiak v.2.3 str. 171-173 (sekcja 7): {@code F1 = widthA - depth - frontT - 4},
     * {@code F2 = widthB - depth - frontT - 4}.
     *
     * <p>Zastępuje legacy {@code TWO_DOORS} dla L-shape — naprawia bug F1=F2=485mm (zamiast np. 346/198 z
     * książki).</p>
     */
    CORNER_TWO_DOORS(CornerTwoDoorsFrontCalcStrategy::new),

    /**
     * Rectangular/blind corner cabinet (Type B): active front (front uchylny) + blind panel (front ślepy). Active front
     * width = frontUchylnyWidthMm; blind panel fills remaining width. Use for BLIND_CORNER, MAGIC_CORNER, LE_MANS
     * mechanisms.
     */
    CORNER_BLIND(CornerBlindPanelFrontCalcStrategy::new),

    /**
     * Built-in refrigerator two-door front (BASE_FRIDGE with fridgeSectionType=TWO_DOORS). Upper front = fridge
     * compartment (height calculated from total minus lower front minus gaps). Lower front = freezer compartment
     * (height from lowerFrontHeightMm). Formula: upperH = cabinetH - lowerFrontH - 3 (gap) - 3 (top offset).
     */
    FRIDGE_TWO_DOORS(FridgeTwoDoorsStrategy::new);

    private final Supplier<FrontCalcInterface> factory;

    FrontTypeEnum(Supplier<FrontCalcInterface> factory) {
        this.factory = factory;
    }

    /**
     * Creates a new instance of the front calculator for this front type.
     *
     * @return a new FrontCalcInterface instance
     */
    public FrontCalcInterface createCalculator() {
        return factory.get();
    }
}
