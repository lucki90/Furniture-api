package pl.lucki.furniture_api.domain.component.hinge;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.util.BoardWeightCalculator;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.HingeThresholdDto;

/**
 * Calculator for determining the required number of hinges for a door panel. Thresholds are loaded from the database
 * via DomainConfigService. Source: Standard furniture industry specifications for Blum hinges.
 */
@Component
@RequiredArgsConstructor
public class HingeCalculator {

    private final DomainConfigService domainConfigService;
    private final BoardWeightCalculator boardWeightCalculator;

    /**
     * Calculates the required number of hinges for a door panel.
     *
     * @param sideWithHinges the height of the door (side where hinges are mounted) in mm
     * @param sideLength     the width of the door in mm
     * @param thickness      the board thickness in mm
     * @param materialCode   the material code for weight calculation (e.g., "CHIPBOARD", "MDF")
     * @return the number of hinges required
     * @throws HingeValidationException if the door is too heavy or too high for available hinges
     */
    public int hingeQuantityCalc(int sideWithHinges, int sideLength, int thickness,
            String materialCode) {
        BigDecimal weight = boardWeightCalculator.calcWeight(sideWithHinges, sideLength, thickness, materialCode);
        return calculateHingeCount(weight, sideWithHinges);
    }

    private int calculateHingeCount(BigDecimal weight, int height) {
        List<HingeThresholdDto> thresholds = domainConfigService.getHingeThresholds();

        return thresholds.stream()
                .filter(threshold -> threshold.matches(height, weight))
                .findFirst()
                .map(HingeThresholdDto::hingeCount)
                .orElseThrow(() -> new HingeValidationException(
                        "ex.validation.hinge.not.found",
                        String.format("Front door is too heavy or too high to fit hinges: weight=%s, height=%d",
                                weight,
                                height),
                        Map.of(
                                "actualWeight", weight.toPlainString(),
                                "actualHeight", String.valueOf(height))));
    }
}
