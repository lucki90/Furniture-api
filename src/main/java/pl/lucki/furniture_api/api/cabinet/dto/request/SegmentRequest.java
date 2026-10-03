package pl.lucki.furniture_api.api.cabinet.dto.request;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DishwasherTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.MicrowaveTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;

/**
 * DTO reprezentujący pojedynczy segment w szafce wielosegmentowej (np. słupek).
 * <p>
 * Segment to pionowa sekcja szafki o określonej wysokości, która może zawierać:
 * <ul>
 *   <li>Szuflady (DRAWER) - wymaga konfiguracji drawerRequest</li>
 *   <li>Drzwi (DOOR) - może mieć półki wewnątrz, frontType = ONE_DOOR lub TWO_DOORS</li>
 *   <li>Otwarte półki (OPEN_SHELF) - bez frontu, frontType = OPEN</li>
 * </ul>
 * <p>
 * Suma wysokości wszystkich segmentów musi być równa wysokości netto szafki
 * (wysokość brutto minus cokół i ewentualny blat).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "segmentRequest")
public class SegmentRequest {

    /**
     * Typ segmentu: DRAWER, DOOR lub OPEN_SHELF.
     */
    @NotNull(message = "ex.segment.type.required")
    private SegmentTypeEnum segmentType;

    /**
     * Wysokość segmentu w mm. Minimalna wysokość segmentu to 100mm.
     */
    @Min(value = CabinetConstraints.SEGMENT_HEIGHT_MIN, message = "ex.segment.height.min")
    @Max(value = CabinetConstraints.SEGMENT_HEIGHT_MAX, message = "ex.segment.height.max")
    private int height;

    /**
     * Kolejność segmentu od góry szafki. 0 = segment najwyżej, 1 = drugi od góry, itd.
     */
    @Min(value = CabinetConstraints.SEGMENT_ORDER_MIN, message = "ex.segment.orderIndex.min")
    @Max(value = CabinetConstraints.SEGMENT_ORDER_MAX, message = "ex.segment.orderIndex.max")
    private int orderIndex;

    /**
     * Konfiguracja szuflad (wymagana dla segmentType = DRAWER). Zawiera: ilość szuflad, model systemu szuflad, opcje
     * HDF.
     */
    @Valid
    private DrawerRequest drawerRequest;

    /**
     * Liczba półek wewnątrz segmentu (dla segmentType = DOOR lub OPEN_SHELF). Domyślnie 0.
     */
    @Min(value = CabinetConstraints.SHELF_QUANTITY_MIN, message = "ex.segment.shelfQuantity.min")
    @Max(value = CabinetConstraints.SHELF_QUANTITY_MAX, message = "ex.segment.shelfQuantity.max")
    private Integer shelfQuantity;

    /**
     * Typ frontu dla segmentu.
     * <ul>
     *   <li>DRAWER - dla segmentu z szufladami</li>
     *   <li>ONE_DOOR - dla segmentu z jednym drzwiami</li>
     *   <li>TWO_DOORS - dla segmentu z dwoma drzwiami</li>
     *   <li>OPEN - dla segmentu otwartego (bez frontu)</li>
     * </ul>
     * Jeśli nie podano, zostanie ustawiony automatycznie na podstawie segmentType.
     */
    private FrontTypeEnum frontType;

    /**
     * Typ wnęki piekarnika dla segmentu {@code segmentType=OVEN} (analogicznie do BASE_OVEN):
     * <ul>
     *   <li>{@code STANDARD} = wnęka 600mm (typowy piekarnik wbudowany)</li>
     *   <li>{@code COMPACT}  = wnęka 455mm (piekarnik kompaktowy)</li>
     * </ul>
     * Gdy ustawione, walidator wymusza {@code height ≥ ovenSlotHeightMm(ovenHeightType)}. Dla pozostałych typów
     * segmentu (DRAWER/DOOR/...) pole jest ignorowane.
     */
    private OvenHeightTypeEnum ovenHeightType;

    /**
     * Typ mikrofalówki dla segmentu {@code segmentType=MICROWAVE} ({@code M38}/{@code M45}); brak = {@code M38}.
     * Wyznacza minimalne światło wnęki (ApplianceNicheSpec). Dla pozostałych typów segmentu pole jest ignorowane.
     */
    private MicrowaveTypeEnum microwaveType;

    /**
     * Szerokość zmywarki dla segmentu {@code segmentType=DISHWASHER} ({@code W45}/{@code W60}); brak = {@code W60}.
     * Wyznacza wymagane światło wnęki (ApplianceNicheSpec). Dla pozostałych typów segmentu pole jest ignorowane.
     */
    private DishwasherTypeEnum dishwasherType;

    /**
     * Podnośnik klapy dla segmentu {@code DOOR} z {@code frontType=UPWARDS} (klapa do góry tylko w najwyższym
     * segmencie); brak = mechanizm domyślny ({@code LiftMechanismTypeEnum.defaultMechanism()}).
     */
    private LiftMechanismTypeEnum liftMechanismType;
}
