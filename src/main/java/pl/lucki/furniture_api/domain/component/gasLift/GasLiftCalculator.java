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
        validateDimensions(sideWithHinges, frontHeight);

        GasLiftResult result = domainConfigService.findGasLift("GTV", sideWithHinges, frontHeight)
                .orElseThrow(() -> new GasLiftValidationException(
                        "ex.validation.gas.lift.not.found",
                        String.format("There is no lift that fits your configuration: width=%d, height=%d",
                                sideWithHinges,
                                frontHeight),
                        Map.of(
                                "actualWidth", String.valueOf(sideWithHinges),
                                "actualHeight", String.valueOf(frontHeight))));

        String forceLabel = result.forceNewtons() + "N";
        String modelCode = LIFT_TYPE_GTV + "_" + forceLabel;

        return LiftComponent.builder()
                .category(ComponentCategoryEnum.LIFT.name())
                .model(modelCode)
                .translationKey(getTranslationKey(modelCode))
                .quantity(result.quantity())
                .force(forceLabel)
                .build();
    }

    // TODO przesylac info ktorej szafki dotyczy blad
    private void validateDimensions(int width, int height) {
        if (width < MIN_DIMENSION) {
            throw new GasLiftValidationException(
                    "ex.validation.gas.lift.width.out.of.range",
                    "Front width is too short or too long: " + width,
                    Map.of(
                            "actualWidth", String.valueOf(width),
                            "minimumWidth", String.valueOf(MIN_DIMENSION)));
        }
        if (height < MIN_DIMENSION) {
            throw new GasLiftValidationException(
                    "ex.validation.gas.lift.height.out.of.range",
                    "Front height is too short or too long: " + height,
                    Map.of(
                            "actualHeight", String.valueOf(height),
                            "minimumHeight", String.valueOf(MIN_DIMENSION)));
        }
    }

    private String getTranslationKey(String modelCode) {
        return componentCatalogService.getVariant(ComponentCategoryEnum.LIFT.name(), modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
