package pl.lucki.furniture_api.domain.component.lift;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;

/**
 * Wspólna baza strategii podnośników Blum Aventos (HK top / HK-S / HF top).
 *
 * <p>Cały dobór (waga frontu → FG → {@code LF = KH × FG} → walidacja → wybór mechanizmu/ramienia/zawiasów) realizuje
 * {@link AventosLiftCalculator}. Ta klasa odpowiada wyłącznie za mapowanie {@link AventosSelectionResult} na komponenty
 * BOM oraz za przełożenie niezgodnej konfiguracji na błąd 422 (user-input error) — zamiast HTTP 500 lub zmyślonego
 * komponentu.</p>
 *
 * <p>Numery katalogowe BLUM (mechanizm, ramię, modele zawiasów) są zaszczepione w katalogu komponentów i
 * tłumaczeniach wraz z realnymi (orientacyjnymi) cenami rynkowymi (changeset 40, 2026-06-12). Podklasy mogą dołożyć
 * dodatkowe komponenty (HF top: ramiona + zawiasy) przez
 * {@link #appendExtraComponents(AventosSelectionResult, List)}.</p>
 */
public abstract class AbstractAventosLiftMechanismStrategy implements LiftMechanismStrategy {

    private static final String LF_PREFIX = "LF=";
    public static final String SINGLE_MECHANISM_MODEL_SUFFIX = "_SINGLE";

    /**
     * Uwaga BOM dla dodatkowego (trzeciego) mechanizmu — dobór z opcją {@code allowThirdLiftMechanism} rozkłada siłę
     * frontu na komplet wzmocniony o trzeci mechanizm ({@code LF / 1.5}). Wtedy obok pary mechanizmów trzeba dokupić
     * trzeci pojedynczy mechanizm — dlatego emitujemy go jako osobny wariant katalogowy z sufiksem {@code _SINGLE}.
     */
    public static final String THIRD_MECHANISM_NOTE = "Trzeci mechanizm Aventos (wzmocnienie ciężkiego frontu, opcja zaawansowana)";

    protected final AventosLiftCalculator calculator;
    protected final ComponentCatalogService componentCatalogService;

    protected AbstractAventosLiftMechanismStrategy(AventosLiftCalculator calculator,
            ComponentCatalogService componentCatalogService) {
        this.calculator = calculator;
        this.componentCatalogService = componentCatalogService;
    }

    @Override
    public List<ComponentDto> calculateLift(LiftCalculationInput input) {
        AventosSelectionResult result = calculator.calculate(input, type());
        if (!result.compatible()) {
            throw new BaseCalculationException(
                    "ex.lift.aventos.not.compatible",
                    "Aventos " + type().name() + " selection failed: " + describeProblem(result)
                            + " | context=" + input.context(),
                    Map.of(
                            "mechanism", type().name(),
                            "reason", describeProblem(result)),
                    true);
        }

        List<ComponentDto> components = new ArrayList<>();
        components.add(buildMechanismComponent(result));
        if (result.requiresThirdMechanism()) {
            components.add(buildThirdMechanismComponent(result));
        }
        appendExtraComponents(result, components);
        return components;
    }

    /**
     * Hook dla podklas — domyślnie brak dodatkowych komponentów (HK top / HK-S to sam mechanizm na froncie).
     * HF top nadpisuje, by dołożyć komplet ramion i zawiasy górne/środkowe.
     */
    protected void appendExtraComponents(AventosSelectionResult result, List<ComponentDto> components) {
        // HK top / HK-S nie mają ramion ani dedykowanych zawiasów — montaż wyłącznie na froncie.
    }

    protected String resolveTranslationKey(String category, String modelCode) {
        return componentCatalogService.getVariant(category, modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }

    private LiftComponent buildMechanismComponent(AventosSelectionResult result) {
        String modelCode = result.recommendedMechanismSku();
        return LiftComponent.builder()
                .category(ComponentCategoryEnum.LIFT.name())
                .model(modelCode)
                .translationKey(resolveTranslationKey(ComponentCategoryEnum.LIFT.name(), modelCode))
                .quantity(result.frontQuantity())
                .force(LF_PREFIX + (long) result.powerFactorLf())
                .build();
    }

    /**
     * Dodatkowy (trzeci) mechanizm wymagany przez dobór z opcją {@code allowThirdLiftMechanism}. Emitowany jako osobny,
     * oznaczony wiersz BOM z wariantem {@code *_SINGLE} (ilość = liczba frontów) — żeby użytkownik i wycena widziały,
     * że dla tego frontu trzeba dokupić dodatkowy pojedynczy mechanizm, a nie kolejną parę standardową.
     */
    private LiftComponent buildThirdMechanismComponent(AventosSelectionResult result) {
        String modelCode = singleMechanismModelCode(result.recommendedMechanismSku());
        return LiftComponent.builder()
                .category(ComponentCategoryEnum.LIFT.name())
                .model(modelCode)
                .translationKey(resolveTranslationKey(ComponentCategoryEnum.LIFT.name(), modelCode))
                .quantity(result.frontQuantity())
                .force(LF_PREFIX + (long) result.powerFactorLf())
                .additionalInfo(List.of(THIRD_MECHANISM_NOTE))
                .build();
    }

    public static String singleMechanismModelCode(String modelCode) {
        return modelCode + SINGLE_MECHANISM_MODEL_SUFFIX;
    }

    private String describeProblem(AventosSelectionResult result) {
        if (!result.errors().isEmpty()) {
            return String.join("; ", result.errors());
        }
        if (!result.warnings().isEmpty()) {
            return String.join("; ", result.warnings());
        }
        return "Brak mechanizmu obejmującego dobór";
    }
}
