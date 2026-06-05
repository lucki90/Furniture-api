package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerOpeningTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer for corner kitchen cabinet (szafka narożna).
 *
 * <p>Handles two physically distinct cabinet types based on mechanism:</p>
 *
 * <p><b>Type A — L-shaped</b> (mechanisms: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360):</p>
 * <ul>
 *   <li>Two widths: widthA (main wall) + widthB (side wall)</li>
 *   <li>Fixed depth: 560mm</li>
 *   <li>CabinetTypeEnum.CORNER → CornerCabinetTypeCalcFormula</li>
 *   <li>Front: TWO_DOORS (default) or CORNER_BIFOLD (harmonijka)</li>
 *   <li>Shelves: 0–4 for FIXED_SHELVES, 0 for carousel mechanisms</li>
 * </ul>
 *
 * <p><b>Type B — Rectangular/Blind</b> (mechanisms: BLIND_CORNER, MAGIC_CORNER_COMFORT, MAGIC_CORNER_STANDARD,
 * LE_MANS_I, LE_MANS_II):</p>
 * <ul>
 *   <li>One width: widthA only (800–1200mm)</li>
 *   <li>Fixed depth: 510mm</li>
 *   <li>CabinetTypeEnum.CORNER_BLIND → CornerBlindCabinetCalcFormula</li>
 *   <li>Front: CORNER_BLIND (active front uchylny + blind panel)</li>
 *   <li>Shelves: 0–2 for BLIND_CORNER, 0 for Magic Corner / Le Mans</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CornerCabinetKitchenCabinetPreparer implements KitchenCabinetPreparer {

    private static final int DEFAULT_SHELF_QUANTITY_TYPE_A = 2;
    private static final int DEFAULT_SHELF_QUANTITY_TYPE_B = 0;
    // Książka Wasiak v.2.3 str. 47 (sekcja 11), 173 (sekcja 7): głębokość Type A = 510mm
    // (spójna z resztą szafek dolnych BASE_*, żeby fronty były w jednej linii).
    private static final int BASE_DEPTH_TYPE_A = 510;
    private static final int BASE_DEPTH_TYPE_B = 510;
    // Wiszący ślepy narożnik ma płytszą, książkową głębokość korpusu (320mm) niż dolny (510mm).
    private static final int UPPER_DEPTH_TYPE_B = 320;
    private static final int DEFAULT_FRONT_UCHYLNY_WIDTH_MM = 500;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        CornerCabinetRequest cornerRequest = cabinetRequest.getCornerRequest();

        if (cornerRequest == null) {
            cornerRequest = CornerCabinetRequest.builder()
                    .widthA(900)
                    .widthB(900)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(DEFAULT_SHELF_QUANTITY_TYPE_A)
                    .upperCabinet(false)
                    .cornerOpeningType(CornerOpeningTypeEnum.TWO_DOORS)
                    .build();
            cabinetRequest.setCornerRequest(cornerRequest);
        }

        // Default mechanism
        if (cornerRequest.getMechanism() == null) {
            cornerRequest.setMechanism(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        // Default opening type for Type A
        if (cornerRequest.getCornerOpeningType() == null) {
            cornerRequest.setCornerOpeningType(CornerOpeningTypeEnum.TWO_DOORS);
        }

        // Set width from widthA (common field for all corner cabinets)
        cabinetRequest.setWidth(cornerRequest.getWidthA());

        // Material settings
        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Back is needed
        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setBackInGroove(false);
        // Przedłużany front (frontExtended) jest opcją szafek wiszących — zachowujemy wartość z requestu
        // wyłącznie dla wiszącego ślepego narożnika. Dla pozostałych wariantów narożnika nie ma sensu (false).
        boolean upperBlindCorner = cornerRequest.isUpperCabinet()
                && cornerRequest.getMechanism() == CornerMechanismTypeEnum.BLIND_CORNER;
        cabinetRequest.setFrontExtended(upperBlindCorner && cabinetRequest.isFrontExtended());

        // No drawers or segments
        cabinetRequest.setDrawerRequest(null);
        cabinetRequest.setSegments(null);

        // Route to Type A or Type B based on mechanism
        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        if (mechanism.isBlindType()) {
            prepareTypeB(cabinetRequest, cornerRequest);
        } else {
            if (cornerRequest.isUpperCabinet()) {
                prepareTypeAUpperCabinet(cabinetRequest, cornerRequest);
            } else {
                prepareTypeABaseCabinet(cabinetRequest, cornerRequest);
            }
        }

        return cabinetRequest;
    }

    // ==================== TYPE A (L-SHAPED) ====================

    private void prepareTypeABaseCabinet(CabinetRequest cabinetRequest, CornerCabinetRequest cornerRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.CORNER);
        cabinetRequest.setDepth(BASE_DEPTH_TYPE_A);
        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setStandingOnFeet(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);

        // Front type: TWO_DOORS or CORNER_BIFOLD
        cabinetRequest.setFrontType(resolveLShapedFrontType(cornerRequest));

        // Shelf quantity
        cabinetRequest.setShelfQuantity(resolveTypeAShelfQuantity(cornerRequest));
    }

    private void prepareTypeAUpperCabinet(CabinetRequest cabinetRequest, CornerCabinetRequest cornerRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.CORNER);
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setStandingOnFeet(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);

        // Ensure mechanism is allowed for upper cabinet
        if (!cornerRequest.getMechanism().isAllowedForUpperCabinet()) {
            cornerRequest.setMechanism(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        // Front type: TWO_DOORS, CORNER_BIFOLD, or ONE_DOOR (BLIND opening — arm B without front)
        cabinetRequest.setFrontType(resolveLShapedFrontType(cornerRequest));

        // Shelf quantity
        cabinetRequest.setShelfQuantity(resolveTypeAShelfQuantity(cornerRequest));
    }

    private FrontTypeEnum resolveLShapedFrontType(CornerCabinetRequest cornerRequest) {
        CornerOpeningTypeEnum openingType = cornerRequest.getCornerOpeningType();
        if (openingType == CornerOpeningTypeEnum.BIFOLD) {
            return FrontTypeEnum.CORNER_BIFOLD;
        }
        if (openingType == CornerOpeningTypeEnum.BLIND) {
            // One door on arm A only — arm B has no front (hidden by adjacent cabinet or wall).
            return FrontTypeEnum.ONE_DOOR;
        }
        // Iter.5a [A6] fix 2026-05-28: CORNER L-shape z TWO_DOORS używa nowej strategii liczącej
        // RÓŻNE szerokości frontów per ramię (książkowa formuła F=widthArm-depth-szczeliny).
        // Wcześniej zwracało FrontTypeEnum.TWO_DOORS (legacy TwoFrontCalcStrategy z błędną formułą
        // depth-T-szczeliny = 2 identyczne fronty ~485mm zamiast np. 346/198 z książki str. 173).
        return FrontTypeEnum.CORNER_TWO_DOORS;
    }

    private int resolveTypeAShelfQuantity(CornerCabinetRequest cornerRequest) {
        if (cornerRequest.getMechanism() == CornerMechanismTypeEnum.FIXED_SHELVES) {
            return cornerRequest.getShelfQuantity() != null
                    ? cornerRequest.getShelfQuantity()
                    : DEFAULT_SHELF_QUANTITY_TYPE_A;
        }
        // CAROUSEL_*, NONE: no shelves (mechanism provides internal storage)
        return 0;
    }

    // ==================== TYPE B (BLIND/RECTANGULAR) ====================

    private void prepareTypeB(CabinetRequest cabinetRequest, CornerCabinetRequest cornerRequest) {
        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();

        // Ślepy narożnik (BLIND_CORNER) może być wiszący — konstrukcja identyczna jak dolna,
        // różni się tylko brakiem nóżek/blatu i montażem na szynie (oraz opcjami przedłużanego frontu,
        // które ride'ują na flagach isHanging/isFrontExtended w CornerBlindCabinetCalcFormula).
        // Magic Corner / Le Mans nie mają wariantu wiszącego — wymuszamy szafkę dolną.
        boolean upperBlind = cornerRequest.isUpperCabinet()
                && mechanism == CornerMechanismTypeEnum.BLIND_CORNER;
        if (cornerRequest.isUpperCabinet() && mechanism != CornerMechanismTypeEnum.BLIND_CORNER) {
            cornerRequest.setUpperCabinet(false);
        }

        cabinetRequest.setCabinetType(CabinetTypeEnum.CORNER_BLIND);
        cabinetRequest.setFrontType(FrontTypeEnum.CORNER_BLIND);
        // Wiszący ślepy narożnik: płytszy korpus 320mm (książka); dolny: 510mm.
        cabinetRequest.setDepth(upperBlind ? UPPER_DEPTH_TYPE_B : BASE_DEPTH_TYPE_B);
        cabinetRequest.setCoveredWithCounterTop(!upperBlind);
        cabinetRequest.setStandingOnFeet(!upperBlind);
        cabinetRequest.setHanging(upperBlind);
        cabinetRequest.setHangingOnRail(upperBlind);
        // wreathConstructionType is only relevant for Type A (L-shaped); clear it for Type B
        // to avoid stale data in persistenceJson when user switches from Type A to Type B.
        cornerRequest.setWreathConstructionType(null);

        // Default frontUchylnyWidthMm if not set
        if (cornerRequest.getFrontUchylnyWidthMm() == null || cornerRequest.getFrontUchylnyWidthMm() <= 0) {
            cornerRequest.setFrontUchylnyWidthMm(DEFAULT_FRONT_UCHYLNY_WIDTH_MM);
        }

        // Shelf quantity: Magic Corner and Le Mans have their own mechanisms — no shelves
        if (mechanism.isMagicCorner() || mechanism.isLeMans()) {
            cabinetRequest.setShelfQuantity(0);
        } else {
            // BLIND_CORNER: 0–2 shelves (user configures)
            cabinetRequest.setShelfQuantity(cornerRequest.getShelfQuantity() != null
                    ? cornerRequest.getShelfQuantity()
                    : DEFAULT_SHELF_QUANTITY_TYPE_B);
        }
    }
}
