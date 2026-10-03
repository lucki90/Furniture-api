package pl.lucki.furniture_api.domain.component.gasLift;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.GasLiftResult;

/**
 * Calculator for selecting the correct gas lift based on front panel dimensions. The selection matrix is loaded from
 * the database via DomainConfigService. Source:
 * https://www.fermag.pl/dokumenty/images/F/dobor_ilosci_podnosnika_gazowego_nn.pdf
 */
@Component
@RequiredArgsConstructor
public class GasLiftCalculator {

    private static final int MIN_DIMENSION = 50;
    private static final String LIFT_TYPE_GTV = "GTV";
    /** Siłowniki odwrócone (hamujące) klapy opadającej — osobna macierz i osobne modele w katalogu. */
    private static final String LIFT_TYPE_GTV_DOWN = "GTV_DOWN";
    private static final String ACTUAL_WIDTH = "actualWidth";
    private static final String ACTUAL_HEIGHT = "actualHeight";

    private final DomainConfigService domainConfigService;
    private final ComponentCatalogService componentCatalogService;

    /**
     * Calculates gas lift component based on front dimensions using database-backed matrix.
     *
     * @param sideWithHinges width of the front panel in mm
     * @param frontHeight    height of the front panel in mm
     * @return LiftComponent with calculated quantity and force
     * @throws GasLiftValidationException if dimensions are out of range or no lift fits
     */
    public LiftComponent calcGTV(int sideWithHinges, int frontHeight) {
        return calcGTV(sideWithHinges, frontHeight, null);
    }

    /**
     * Calculates gas lift component with optional context used in validation/log messages.
     *
     * @param sideWithHinges width of the front panel in mm
     * @param frontHeight    height of the front panel in mm
     * @param context        optional cabinet/front context for diagnostics
     * @return LiftComponent with calculated quantity and force
     */
    public LiftComponent calcGTV(int sideWithHinges, int frontHeight, String context) {
        return calc(LIFT_TYPE_GTV, sideWithHinges, frontHeight, context);
    }

    /**
     * Siłowniki odwrócone GTV dla klapy opadającej (segment słupka {@code DOWNWARDS}) — macierz {@code GTV_DOWN},
     * model {@code GTV_DOWN_<siła>N}. Zwykły podnośnik GTV wypychałby klapę zamiast hamować opadanie.
     */
    public LiftComponent calcGtvDropDown(int sideWithHinges, int frontHeight, String context) {
        return calc(LIFT_TYPE_GTV_DOWN, sideWithHinges, frontHeight, context);
    }

    private LiftComponent calc(String liftType, int sideWithHinges, int frontHeight, String context) {
        validateDimensions(sideWithHinges, frontHeight, context);

        GasLiftResult result = domainConfigService.findGasLift(liftType, sideWithHinges, frontHeight)
                .orElseThrow(() -> new GasLiftValidationException(
                        "ex.validation.gas.lift.not.found",
                        String.format("There is no lift that fits your configuration: width=%d, height=%d%s",
                                sideWithHinges,
                                frontHeight,
                                formatContextSuffix(context)),
                        buildArguments(sideWithHinges, frontHeight, context)));

        String forceLabel = result.forceNewtons() + "N";
        String modelCode = liftType + "_" + forceLabel;

        return LiftComponent.builder()
                .category(ComponentCategoryEnum.LIFT.name())
                .model(modelCode)
                .translationKey(getTranslationKey(modelCode))
                .quantity(result.quantity())
                .force(forceLabel)
                .build();
    }

    private void validateDimensions(int width, int height, String context) {
        if (width < MIN_DIMENSION) {
            throw new GasLiftValidationException(
                    "ex.validation.gas.lift.width.out.of.range",
                    "Front width is too short or too long: " + width + formatContextSuffix(context),
                    buildDimensionArguments(ACTUAL_WIDTH, width, "minimumWidth", MIN_DIMENSION, context));
        }
        if (height < MIN_DIMENSION) {
            throw new GasLiftValidationException(
                    "ex.validation.gas.lift.height.out.of.range",
                    "Front height is too short or too long: " + height + formatContextSuffix(context),
                    buildDimensionArguments(ACTUAL_HEIGHT, height, "minimumHeight", MIN_DIMENSION, context));
        }
    }

    private Map<String, String> buildArguments(int width, int height, String context) {
        return context == null || context.isBlank()
                ? Map.of(
                ACTUAL_WIDTH, String.valueOf(width),
                ACTUAL_HEIGHT, String.valueOf(height))
                : Map.of(
                        ACTUAL_WIDTH, String.valueOf(width),
                        ACTUAL_HEIGHT, String.valueOf(height),
                        "context", context);
    }

    private Map<String, String> buildDimensionArguments(String actualKey, int actualValue,
            String minimumKey, int minimumValue, String context) {
        return context == null || context.isBlank()
                ? Map.of(
                actualKey, String.valueOf(actualValue),
                minimumKey, String.valueOf(minimumValue))
                : Map.of(
                        actualKey, String.valueOf(actualValue),
                        minimumKey, String.valueOf(minimumValue),
                        "context", context);
    }

    private String formatContextSuffix(String context) {
        return context == null || context.isBlank() ? "" : ", context=" + context;
    }

    private String getTranslationKey(String modelCode) {
        return componentCatalogService.getVariant(ComponentCategoryEnum.LIFT.name(), modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
