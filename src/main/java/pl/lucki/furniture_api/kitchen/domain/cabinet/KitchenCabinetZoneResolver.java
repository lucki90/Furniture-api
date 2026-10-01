package pl.lucki.furniture_api.kitchen.domain.cabinet;

import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;

/**
 * Jedyne miejsce wyznaczania strefy montażu szafki projektu kuchni.
 *
 * <p>Sam {@link KitchenCabinetTypeEnum} nie wystarcza: górna szafka narożna nie ma własnego typu
 * ({@code CORNER_CABINET} + {@code cornerRequest.upperCabinet=true}), więc metody typu, np.
 * {@link KitchenCabinetTypeEnum#isUpperCabinet()} czy {@link KitchenCabinetTypeEnum#requiresCountertop()}, traktują ją
 * jak szafkę dolną. Kod kalkulacji i walidacji projektu powinien pytać o strefę tutaj.</p>
 *
 * <p>Reguła górnego narożnika odwzorowuje normalizację z {@code CornerCabinetKitchenCabinetPreparer}: Magic Corner i
 * Le Mans nie mają wariantu wiszącego, więc flaga {@code upperCabinet} jest dla nich ignorowana. Dzięki temu wynik
 * jest taki sam przed i po przygotowaniu requestu.</p>
 *
 * <p>Spójne z frontendem: {@code getCabinetZone()} w {@code kitchen-state.model.ts}.</p>
 */
public final class KitchenCabinetZoneResolver {

    private KitchenCabinetZoneResolver() {
    }

    /**
     * Zwraca strefę szafki. Brak typu traktowany jest jak szafka dolna (bezpieczny default walidacji).
     */
    public static KitchenCabinetZone resolve(ProjectCabinetRequest cabinet) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
        if (type == null) {
            return KitchenCabinetZone.BOTTOM;
        }
        if (type.isFullHeightAnchor()) {
            return KitchenCabinetZone.FULL;
        }
        if (type.isUpperCabinet() || isUpperCorner(type, cabinet.getCornerRequest())) {
            return KitchenCabinetZone.TOP;
        }
        return KitchenCabinetZone.BOTTOM;
    }

    /**
     * Czy szafka jest wisząca (strefa {@link KitchenCabinetZone#TOP}), łącznie z górną szafką narożną.
     */
    public static boolean isUpper(ProjectCabinetRequest cabinet) {
        return resolve(cabinet) == KitchenCabinetZone.TOP;
    }

    /**
     * Czy szafka jest przykryta blatem. Górna szafka narożna nigdy nie ma blatu.
     */
    public static boolean requiresCountertop(ProjectCabinetRequest cabinet) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
        return type != null && type.requiresCountertop() && !isUpper(cabinet);
    }

    /**
     * Czy szafka stoi na cokole. Górna szafka narożna nie ma cokołu ani nóżek.
     */
    public static boolean requiresPlinth(ProjectCabinetRequest cabinet) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
        return type != null && type.requiresPlinth() && !isUpper(cabinet);
    }

    private static boolean isUpperCorner(KitchenCabinetTypeEnum type, CornerCabinetRequest cornerRequest) {
        if (type != KitchenCabinetTypeEnum.CORNER_CABINET || cornerRequest == null || !cornerRequest.isUpperCabinet()) {
            return false;
        }
        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        boolean upperNotSupported = mechanism != null
                && mechanism.isBlindType()
                && mechanism != CornerMechanismTypeEnum.BLIND_CORNER;
        return !upperNotSupported;
    }
}
