package pl.lucki.furniture_api.kitchen.domain;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;
import pl.lucki.furniture_api.domain.validation.DimensionValidator;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPositionDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.KitchenCabinetPreparerFactory;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.KitchenValidatorFactory;
import pl.lucki.furniture_api.kitchen.domain.layout.KitchenLayoutCalculator;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenCabinetPlacement;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenLayout;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenService {

    private final AloneCabinetFacade aloneCabinetFacade;
    private final KitchenLayoutCalculator kitchenLayoutCalculator;
    private final DimensionValidator dimensionValidator;

    public CabinetResponse calculate(CabinetRequest cabinetRequest) {
        validate(cabinetRequest);
        validateDimensions(cabinetRequest);

        CabinetRequest validatedRequest = prepareRequest(cabinetRequest);

        return aloneCabinetFacade.calculate(validatedRequest);
    }

    private static CabinetRequest prepareRequest(CabinetRequest cabinetRequest) {
        return KitchenCabinetPreparerFactory.createStrategy(cabinetRequest.getKitchenCabinetType())
                .prepare(cabinetRequest);
    }

    private static void validate(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getKitchenCabinetType() == null) {
            throw new KitchenServiceValidationException("Kitchen cabinet type must be provided");
        }
        List<String> errors = new ArrayList<>();
        KitchenValidatorFactory.createStrategy(cabinetRequest.getKitchenCabinetType())
                .validate(cabinetRequest, errors);
        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    /**
     * Validates cabinet dimensions against physical constraints (max sheet size, etc.).
     */
    private void validateDimensions(CabinetRequest request) {
        dimensionValidator.validateCabinetDimensions(
                request.getWidth(),
                request.getHeight(),
                request.getDepth()
        );
    }

    /// kitchen wall
    public KitchenLayoutResponse calculateLayout(KitchenLayoutRequest request
    ) {
        KitchenLayout layout =
                kitchenLayoutCalculator.calculate(
                        request.getWall(),
                        mapToPlacements(request.getCabinets())
                );

        return mapToResponse(layout);
    }

    private List<KitchenCabinetPlacement> mapToPlacements(
            List<KitchenCabinetRequest> cabinets
    ) {
        return cabinets.stream()
                .map(req -> {
                    KitchenCabinetPlacement p = new KitchenCabinetPlacement();
                    p.setCabinetId(req.getCabinetId());
                    p.setWidth(req.getWidth());
                    p.setHeight(req.getHeight());
                    return p;
                })
                .toList();
    }

    private KitchenLayoutResponse mapToResponse(KitchenLayout layout) {

        KitchenLayoutResponse response = new KitchenLayoutResponse();
        response.setWallLength(layout.getWall().getLength());
        response.setUsedWidth(layout.getUsedWidth());
        response.setRemainingWidth(layout.getRemainingWidth());
        response.setFits(layout.isFits());

        List<CabinetPositionDto> cabinetDtos =
                layout.getCabinets().stream()
                        .map(c -> {
                            CabinetPositionDto dto = new CabinetPositionDto();
                            dto.setCabinetId(c.getCabinetId());
                            dto.setX(c.getX());
                            dto.setY(c.getY());
                            dto.setWidth(c.getWidth());
                            dto.setHeight(c.getHeight());
                            return dto;
                        })
                        .toList();

        response.setCabinets(cabinetDtos);
        return response;
    }

}
