package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;

/**
 * Pozycja ceny projektu poza szafkami — koszt netto w kategoriach wyceny (materiały, komponenty, prace).
 *
 * @param wallType ściana pozycji; {@code null} dla łączenia blatów w narożniku (dotyczy dwóch ścian)
 */
public record ProjectExtraCostItem(
        ExtraCostKind kind,
        WallTypeEnum wallType,
        BigDecimal materials,
        BigDecimal components,
        BigDecimal jobs) {

    public BigDecimal total() {
        return orZero(materials).add(orZero(components)).add(orZero(jobs));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
