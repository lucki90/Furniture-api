package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureType;

/**
 * Response z kalkulacji obudowy bocznej dla jednej strony jednej szafki.
 * Obudowa może się składać z kilku płyt (np. SIDE_PLATE_WITH_PLINTH → płyta boczna + cokół prostopadły).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnclosureResponse {

    /**
     * ID szafki, dla której obliczono obudowę.
     */
    private String cabinetId;

    /**
     * Czy obudowa jest po lewej stronie szafki (true = lewa, false = prawa).
     */
    private boolean leftSide;

    /**
     * Typ zastosowanej obudowy.
     */
    private EnclosureType enclosureType;

    /**
     * Lista wygenerowanych płyt z wymiarami i kosztami materiału.
     */
    private List<EnclosureBoardDto> boards;

    /**
     * Suma kosztów materiału (wszystkich płyt).
     */
    private BigDecimal materialCost;

    /**
     * Suma kosztów cięcia (wszystkich płyt).
     */
    private BigDecimal cuttingCost;

    /**
     * Całkowity koszt obudowy (materialCost + cuttingCost).
     */
    private BigDecimal totalCost;
}
