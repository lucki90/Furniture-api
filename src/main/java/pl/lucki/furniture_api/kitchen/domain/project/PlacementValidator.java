package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Walidator sprawdzający czy szafki mieszczą się na ścianie kuchennej. Sprawdza: - Czy szafki nie wychodzą poza granice
 * ściany (X i Y) - Czy szafki się nie nakładają
 */
@Component
@Slf4j
public class PlacementValidator {

    /**
     * Waliduje rozmieszczenie szafek na ścianie.
     *
     * @param wall     wymiary ściany
     * @param cabinets lista szafek z pozycjami
     * @throws KitchenLayoutException jeśli szafki nie mieszczą się lub nakładają
     */
    public void validate(KitchenWallRequest wall, List<ProjectCabinetRequest> cabinets) {
        log.debug("Validating placement for {} cabinets on wall {}x{}mm",
                cabinets.size(), wall.getLength(), wall.getHeight());

        // Najpierw walidacja kontekstowa (UPPER nad TALL) — daje bardziej precyzyjny błąd
        // niż generalne "przekracza granicę ściany"
        validateUpperAboveTallFits(cabinets, wall.getHeight());

        for (ProjectCabinetRequest cabinet : cabinets) {
            validateCabinetBounds(wall, cabinet);
        }

        validateNoOverlaps(cabinets);

        log.debug("Placement validation passed for all {} cabinets", cabinets.size());
    }

    /**
     * Waliduje rozmieszczenie szafek na ścianie z określonym typem.
     *
     * @param wallType typ ściany
     * @param widthMm  szerokość ściany w mm
     * @param heightMm wysokość ściany w mm
     * @param cabinets lista szafek z pozycjami
     * @throws KitchenLayoutException jeśli szafki nie mieszczą się lub nakładają
     */
    public void validateForWall(WallTypeEnum wallType, int widthMm, int heightMm,
            List<ProjectCabinetRequest> cabinets) {
        log.debug("Validating placement for {} cabinets on {} wall {}x{}mm",
                cabinets.size(), wallType, widthMm, heightMm);

        validateUpperAboveTallFits(cabinets, heightMm);

        for (ProjectCabinetRequest cabinet : cabinets) {
            validateCabinetBoundsGeneric(widthMm, heightMm, cabinet);
        }

        validateNoOverlaps(cabinets);

        log.debug("Placement validation passed for all {} cabinets on {} wall",
                cabinets.size(), wallType);
    }

    /**
     * Sprawdza czy szafka mieści się w granicach ściany (generic version).
     */
    private void validateCabinetBoundsGeneric(int wallWidth, int wallHeight,
            ProjectCabinetRequest cabinet) {
        int cabinetEndX = cabinet.getPositionX() + cabinet.getWidth();
        int cabinetTopY = cabinet.getPositionY() + cabinet.getHeight();

        // Sprawdź szerokość (X)
        if (cabinetEndX > wallWidth) {
            throw KitchenLayoutException.cabinetExceedsWallWidth(
                    cabinet.getCabinetId(), cabinetEndX, wallWidth);
        }

        // Sprawdź wysokość (Y)
        if (cabinetTopY > wallHeight) {
            throw KitchenLayoutException.cabinetExceedsWallHeight(
                    cabinet.getCabinetId(), cabinetTopY, wallHeight);
        }

        // Sprawdź czy pozycja X nie jest ujemna
        if (cabinet.getPositionX() < 0) {
            throw KitchenLayoutException.invalidPosition(
                    cabinet.getCabinetId(), "Position X cannot be negative");
        }

        // Sprawdź czy pozycja Y nie jest ujemna
        if (cabinet.getPositionY() < 0) {
            throw KitchenLayoutException.invalidPosition(
                    cabinet.getCabinetId(), "Position Y cannot be negative");
        }
    }

    /**
     * Sprawdza czy szafka mieści się w granicach ściany.
     */
    private void validateCabinetBounds(KitchenWallRequest wall, ProjectCabinetRequest cabinet) {
        int cabinetEndX = cabinet.getPositionX() + cabinet.getWidth();
        int cabinetTopY = cabinet.getPositionY() + cabinet.getHeight();

        // Sprawdź szerokość (X)
        if (cabinetEndX > wall.getLength()) {
            throw KitchenLayoutException.cabinetExceedsWallWidth(
                    cabinet.getCabinetId(), cabinetEndX, wall.getLength());
        }

        // Sprawdź wysokość (Y)
        if (cabinetTopY > wall.getHeight()) {
            throw KitchenLayoutException.cabinetExceedsWallHeight(
                    cabinet.getCabinetId(), cabinetTopY, wall.getHeight());
        }

        // Sprawdź czy pozycja X nie jest ujemna
        if (cabinet.getPositionX() < 0) {
            throw KitchenLayoutException.invalidPosition(
                    cabinet.getCabinetId(), "Position X cannot be negative");
        }

        // Sprawdź czy pozycja Y nie jest ujemna
        if (cabinet.getPositionY() < 0) {
            throw KitchenLayoutException.invalidPosition(
                    cabinet.getCabinetId(), "Position Y cannot be negative");
        }
    }

    /**
     * Sprawdza czy szafki się nie nakładają. Uwzględnia zarówno oś X jak i Y (szafki górne vs dolne nie nakładają
     * się).
     */
    private void validateNoOverlaps(List<ProjectCabinetRequest> cabinets) {
        for (int i = 0; i < cabinets.size(); i++) {
            for (int j = i + 1; j < cabinets.size(); j++) {
                ProjectCabinetRequest cab1 = cabinets.get(i);
                ProjectCabinetRequest cab2 = cabinets.get(j);

                if (doOverlap(cab1, cab2)) {
                    throw KitchenLayoutException.cabinetsOverlap(
                            cab1.getCabinetId(), cab2.getCabinetId());
                }
            }
        }
    }

    /**
     * Waliduje minimalną przestrzeń roboczą między blatem a szafkami wiszącymi (min. 450mm). Wywołać po obliczeniu
     * positionY dla wszystkich szafek.
     *
     * @param cabinets         lista szafek z obliczonymi positionY
     * @param countertopHeight wysokość blatu od podłogi (cokół + maks. korpus + blat) w mm
     * @throws KitchenServiceValidationException jeśli odstęp < 450mm
     */
    public void validateWorkspaceGap(List<ProjectCabinetRequest> cabinets, int countertopHeight) {
        for (ProjectCabinetRequest cabinet : cabinets) {
            if (!cabinet.getKitchenCabinetType().isUpperCabinet()) {
                continue;
            }

            int gap = cabinet.getPositionY() - countertopHeight;

            if (gap < CabinetConstraints.MIN_WORKSPACE_GAP_MM) {
                throw new KitchenServiceValidationException(
                        "ex.workspace.gap.too.small",
                        String.format(
                                "Szafka wisząca '%s': minimalna przestrzeń robocza wynosi %d mm, aktualna: %d mm",
                                cabinet.getCabinetId(),
                                CabinetConstraints.MIN_WORKSPACE_GAP_MM,
                                gap
                        ),
                        Map.of(
                                "cabinetId", cabinet.getCabinetId(),
                                "minimumGap", String.valueOf(CabinetConstraints.MIN_WORKSPACE_GAP_MM),
                                "actualGap", String.valueOf(gap))
                );
            }
        }
    }

    /**
     * Waliduje czy szafka wisząca nad słupkiem mieści się w dostępnej przestrzeni.
     *
     * <p>Gdy szafka wisząca (UPPER_*) ma kotwicę (TALL_CABINET lub BASE_FRIDGE) w tym samym zasięgu X,
     * wykonuje dwa niezależne sprawdzenia:
     * <ol>
     *   <li><b>Kolizja geometryczna</b> (zawsze): {@code positionY >= tallTop} —
     *       szafka nie wchodzi fizycznie w kotwicę. Błąd: {@code ex.upper.above.tall.overlap}.</li>
     *   <li><b>Minimalny odstęp</b> (tylko gdy {@code gapFromAnchorMm != null}):
     *       {@code positionY - tallTop >= gapFromAnchorMm} — szafka zachowuje wymagany odstęp.
     *       Błąd: {@code ex.upper.above.tall.gap.too.small}.</li>
     *   <li><b>Granica sufitu</b>: {@code positionY + height <= wallHeight}.
     *       Błąd: {@code ex.upper.above.tall.exceeds.ceiling}.</li>
     * </ol>
     *
     * <p>Semantyka {@code gapFromAnchorMm}: pole służy wyłącznie do walidacji minimalnego odstępu.
     * Pozycja szafki wiszącej obliczana jest zawsze od sufitu
     * ({@code wallH - fillerH - cabinetH}), niezależnie od wartości tego pola.</p>
     */
    void validateUpperAboveTallFits(List<ProjectCabinetRequest> cabinets, int wallHeightMm) {
        // Kotwica = pełnowysoka szafka (FULL zone): TALL_CABINET lub BASE_FRIDGE.
        // Spójne z CabinetPositionCalculator.findMaxTallTopInXRange i frontendem (isFullHeightAnchor).
        List<ProjectCabinetRequest> talls = cabinets.stream()
                .filter(c -> c.getKitchenCabinetType() != null && c.getKitchenCabinetType().isFullHeightAnchor())
                .toList();

        if (talls.isEmpty()) {
            return;
        }

        for (ProjectCabinetRequest upper : cabinets) {
            if (upper.getKitchenCabinetType() == null || !upper.getKitchenCabinetType().isUpperCabinet()) {
                continue;
            }

            int upperXStart = upper.getPositionX();
            int upperXEnd = upper.getPositionX() + upper.getWidth();

            for (ProjectCabinetRequest tall : talls) {
                int tallXStart = tall.getPositionX();
                int tallXEnd = tall.getPositionX() + tall.getWidth();
                boolean overlapsX = upperXStart < tallXEnd && upperXEnd > tallXStart;
                if (!overlapsX) {
                    continue;
                }

                // tall.positionY uwzględnia cokół (frontend builder wysyła plinthHeightMm dla TALL/BASE_FRIDGE).
                int tallTop = tall.getPositionY() + tall.getHeight();

                // 1. Walidacja geometryczna — szafka wisząca nachodzi na kotwicę (zawsze)
                if (upper.getPositionY() < tallTop) {
                    throw new KitchenServiceValidationException(
                            "ex.upper.above.tall.overlap",
                            String.format(
                                    "Szafka wisząca '%s' (positionY=%d) nachodzi na kotwicę '%s' (top=%d).",
                                    upper.getCabinetId(), upper.getPositionY(),
                                    tall.getCabinetId(), tallTop
                            ),
                            Map.of(
                                    "upperCabinetId", upper.getCabinetId(),
                                    "tallCabinetId", tall.getCabinetId(),
                                    "tallTop", String.valueOf(tallTop),
                                    "upperPositionY", String.valueOf(upper.getPositionY())
                            )
                    );
                }

                // 2. Walidacja minimalnego odstępu — tylko gdy gapFromAnchorMm jest jawnie ustawione
                if (upper.getGapFromAnchorMm() != null) {
                    int actualGap = upper.getPositionY() - tallTop;
                    int requiredGap = upper.getGapFromAnchorMm();
                    if (actualGap < requiredGap) {
                        throw new KitchenServiceValidationException(
                                "ex.upper.above.tall.gap.too.small",
                                String.format(
                                        "Szafka wisząca '%s' jest za blisko kotwicy '%s': odstęp=%dmm, wymagany=%dmm.",
                                        upper.getCabinetId(), tall.getCabinetId(), actualGap, requiredGap
                                ),
                                Map.of(
                                        "upperCabinetId", upper.getCabinetId(),
                                        "tallCabinetId", tall.getCabinetId(),
                                        "actualGap", String.valueOf(actualGap),
                                        "requiredGap", String.valueOf(requiredGap),
                                        "tallTop", String.valueOf(tallTop),
                                        "upperPositionY", String.valueOf(upper.getPositionY())
                                )
                        );
                    }
                }

                // 3. Walidacja sufitu — szafka wisząca powyżej ściany
                if (upper.getPositionY() + upper.getHeight() > wallHeightMm) {
                    throw new KitchenServiceValidationException(
                            "ex.upper.above.tall.exceeds.ceiling",
                            String.format(
                                    "Szafka wisząca '%s' nad kotwicą '%s' wykracza poza sufit (top=%d > wallHeight=%d).",
                                    upper.getCabinetId(), tall.getCabinetId(),
                                    upper.getPositionY() + upper.getHeight(), wallHeightMm
                            ),
                            Map.of(
                                    "upperCabinetId", upper.getCabinetId(),
                                    "tallCabinetId", tall.getCabinetId(),
                                    "upperTop", String.valueOf(upper.getPositionY() + upper.getHeight()),
                                    "wallHeightMm", String.valueOf(wallHeightMm)
                            )
                    );
                }
            }
        }
    }

    /**
     * Sprawdza czy dwie szafki się nakładają (AABB collision detection).
     *
     * <p>Szafki wiszące (UPPER_*) i dolne/słupki (BOTTOM/FULL) montowane są na różnych
     * głębokościach ściany — nigdy fizycznie nie kolidują, nawet jeśli mają ten sam X i Y. Dlatego para szafka wisząca
     * + szafka dolna/słupek zawsze zwraca false.</p>
     */
    private boolean doOverlap(ProjectCabinetRequest cab1, ProjectCabinetRequest cab2) {
        // Szafka wisząca i dolna/słupek nigdy nie kolidują (różne głębokości montażu).
        // Null-safe: brak typu → traktuj jako nie-wisząca (bezpieczny default).
        boolean cab1IsUpper = cab1.getKitchenCabinetType() != null && cab1.getKitchenCabinetType().isUpperCabinet();
        boolean cab2IsUpper = cab2.getKitchenCabinetType() != null && cab2.getKitchenCabinetType().isUpperCabinet();
        if (cab1IsUpper != cab2IsUpper) {
            return false;
        }

        // Prostokąt 1: (x1, y1) do (x1 + w1, y1 + h1)
        int x1Min = cab1.getPositionX();
        int x1Max = cab1.getPositionX() + cab1.getWidth();
        int y1Min = cab1.getPositionY();
        int y1Max = cab1.getPositionY() + cab1.getHeight();

        // Prostokąt 2: (x2, y2) do (x2 + w2, y2 + h2)
        int x2Min = cab2.getPositionX();
        int x2Max = cab2.getPositionX() + cab2.getWidth();
        int y2Min = cab2.getPositionY();
        int y2Max = cab2.getPositionY() + cab2.getHeight();

        // Sprawdź czy prostokąty się przecinają
        boolean overlapX = x1Min < x2Max && x1Max > x2Min;
        boolean overlapY = y1Min < y2Max && y1Max > y2Min;

        return overlapX && overlapY;
    }
}
