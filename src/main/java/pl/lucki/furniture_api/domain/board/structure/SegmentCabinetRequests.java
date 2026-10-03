package pl.lucki.furniture_api.domain.board.structure;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Request jednego segmentu szafki segmentowej liczony jak osobna szafka: wysokość segmentu, front segmentu i jego
 * podnośnik, pozostałe parametry (wymiary, materiały, ustawienia) z szafki. Wspólny dla frontów segmentów
 * i doboru okuć klapy, żeby oba miejsca widziały ten sam segment.
 */
public final class SegmentCabinetRequests {

    private SegmentCabinetRequests() {
    }

    public static CabinetRequest forSegment(CabinetRequest original, SegmentRequest segment, FrontTypeEnum frontType) {
        return CabinetRequest.builder()
                .kitchenCabinetType(original.getKitchenCabinetType())
                .cabinetType(original.getCabinetType())
                .openingType(original.getOpeningType())
                .height(segment.getHeight())
                .width(original.getWidth())
                .depth(original.getDepth())
                .shelfQuantity(0)
                .frontType(frontType)
                .liftMechanismType(segment.getLiftMechanismType())
                .allowThirdLiftMechanism(original.isAllowThirdLiftMechanism())
                .frontMountingType(original.getFrontMountingType())
                .varnishedFront(original.isVarnishedFront())
                .isFrontExtended(original.isFrontExtended())
                .drawerRequest(segment.getDrawerRequest())
                .materialRequest(original.getMaterialRequest())
                .needBacks(original.isNeedBacks())
                .isStandingOnFeet(original.isStandingOnFeet())
                .isCoveredWithCounterTop(false)
                .isHanging(original.isHanging())
                .isHangingOnRail(original.isHangingOnRail())
                .isBackInGroove(original.isBackInGroove())
                .dimensionSettings(original.getDimensionSettings())
                .segments(null)
                .build();
    }
}
