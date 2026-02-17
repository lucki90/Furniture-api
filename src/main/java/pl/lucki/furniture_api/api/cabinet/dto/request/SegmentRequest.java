package pl.lucki.furniture_api.api.cabinet.dto.request;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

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
    private SegmentTypeEnum segmentType;

    /**
     * Wysokość segmentu w mm.
     * Minimalna wysokość segmentu to 100mm.
     */
    private int height;

    /**
     * Kolejność segmentu od góry szafki.
     * 0 = segment najwyżej, 1 = drugi od góry, itd.
     */
    private int orderIndex;

    /**
     * Konfiguracja szuflad (wymagana dla segmentType = DRAWER).
     * Zawiera: ilość szuflad, model systemu szuflad, opcje HDF.
     */
    private DrawerRequest drawerRequest;

    /**
     * Liczba półek wewnątrz segmentu (dla segmentType = DOOR lub OPEN_SHELF).
     * Domyślnie 0.
     */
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
}
