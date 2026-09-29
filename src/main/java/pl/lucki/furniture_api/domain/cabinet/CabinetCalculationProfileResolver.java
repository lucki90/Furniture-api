package pl.lucki.furniture_api.domain.cabinet;

import java.util.Map;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Jedyne miejsce normalizacji nowego sposobu osadzenia frontu i legacy aliasu {@code INTERNAL}.
 */
@Component
public class CabinetCalculationProfileResolver {

    /**
     * Rozwiązuje efektywny profil bez mutowania wejściowego DTO.
     *
     * <p>Brak sposobu osadzenia oznacza {@code OVERLAY}. Legacy {@code INTERNAL} oznacza
     * {@code STANDARD + INSET}; jawne {@code INTERNAL + OVERLAY} jest konfliktem kontraktu.</p>
     */
    public ResolvedCabinetProfile resolve(CabinetRequest request) {
        if (request == null || request.getCabinetType() == null) {
            throw new BoardServiceException(
                    "ex.cabinet.type.required",
                    "Cabinet type is required to resolve calculation profile");
        }

        CabinetTypeEnum requestedCarcass = request.getCabinetType();
        FrontMountingTypeEnum requestedMounting = request.getFrontMountingType();

        if (requestedCarcass == CabinetTypeEnum.INTERNAL) {
            if (requestedMounting == FrontMountingTypeEnum.OVERLAY) {
                throw new BoardServiceException(
                        "ex.cabinet.front.mounting.legacy.conflict",
                        "Legacy cabinetType=INTERNAL conflicts with frontMountingType=OVERLAY",
                        Map.of("cabinetType", "INTERNAL", "frontMountingType", "OVERLAY"));
            }
            FrontMountingTypeEnum effectiveMounting = request.getFrontType() == FrontTypeEnum.OPEN
                    ? FrontMountingTypeEnum.OVERLAY
                    : FrontMountingTypeEnum.INSET;
            return new ResolvedCabinetProfile(CabinetTypeEnum.STANDARD, effectiveMounting, true);
        }

        FrontMountingTypeEnum effectiveMounting = requestedMounting != null
                ? requestedMounting
                : FrontMountingTypeEnum.OVERLAY;
        if (request.getFrontType() == FrontTypeEnum.OPEN) {
            effectiveMounting = FrontMountingTypeEnum.OVERLAY;
        }
        return new ResolvedCabinetProfile(requestedCarcass, effectiveMounting, false);
    }
}
