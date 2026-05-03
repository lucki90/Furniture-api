package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Template Method base class for kitchen cabinet preparers.
 *
 * <p>Subclasses must provide the front type and may override hooks to alter
 * behaviour for specific cabinet types (hanging, counter-top, drawers, etc.).</p>
 *
 * <p>Preparation order (final):</p>
 * <ol>
 *   <li>cabinetType (formula)</li>
 *   <li>coveredWithCounterTop / hanging / hangingOnRail / backInGroove</li>
 *   <li>frontExtended (overridable)</li>
 *   <li>frontType</li>
 *   <li>drawerRequest (overridable)</li>
 *   <li>needBacks / standingOnFeet</li>
 *   <li>materialRequest (CHIPBOARD 18mm)</li>
 *   <li>additionalPreparations hook</li>
 * </ol>
 */
public abstract class AbstractKitchenCabinetPreparer implements KitchenCabinetPreparer {

    /**
     * Template method — defines the preparation order.
     */
    @Override
    public final CabinetRequest prepare(CabinetRequest req) {
        req.setCabinetType(determineCabinetType(req));
        req.setCoveredWithCounterTop(isCoveredWithCounterTop());
        req.setHanging(isHanging());
        req.setHangingOnRail(isHangingOnRail());
        req.setBackInGroove(false);
        applyFrontExtended(req);
        req.setFrontType(determineFrontType(req));
        req.setDrawerRequest(buildDrawerRequest(req));
        req.setNeedBacks(needBacks());
        req.setStandingOnFeet(standingOnFeet());
        applyMaterialDefaults(req);
        additionalPreparations(req);
        return req;
    }

    // ---- Abstract ----

    /**
     * Front type to assign.
     */
    protected abstract FrontTypeEnum determineFrontType(CabinetRequest req);

    // ---- Hooks with defaults matching BASE cabinet behaviour ----

    /**
     * Cabinet calculation formula. Base cabinets check {@code bottomWreathOnFloor}; upper cabinets always return
     * STANDARD.
     */
    protected CabinetTypeEnum determineCabinetType(CabinetRequest req) {
        return req.isBottomWreathOnFloor() ? CabinetTypeEnum.BOTTOM_ON_FLOOR : CabinetTypeEnum.STANDARD;
    }

    /**
     * {@code true} for base cabinets (default); {@code false} for upper/tall.
     */
    protected boolean isCoveredWithCounterTop() {
        return true;
    }

    /**
     * {@code false} for base/tall (default); {@code true} for upper.
     */
    protected boolean isHanging() {
        return false;
    }

    /**
     * {@code false} for base/tall (default); {@code true} for upper.
     */
    protected boolean isHangingOnRail() {
        return false;
    }

    /**
     * {@code true} by default; freestanding / dishwasher-type cabinets return {@code false}.
     */
    protected boolean needBacks() {
        return true;
    }

    /**
     * {@code true} for base (default); {@code false} for upper/tall/freestanding.
     */
    protected boolean standingOnFeet() {
        return true;
    }

    /**
     * Applies frontExtended to the request. Default: force {@code false} (base cabinet behaviour). Upper cabinets that
     * support lift-up should override to a no-op so the value already in the request (supplied by the user) is
     * preserved.
     */
    protected void applyFrontExtended(CabinetRequest req) {
        req.setFrontExtended(false);
    }

    /**
     * Drawer request to place into the cabinet request. Called before {@link #additionalPreparations}, so the original
     * request value ({@code req.getDrawerRequest()}) is still accessible at this point. Default: zero-drawer request.
     */
    @SuppressWarnings("java:S1172")
    protected DrawerRequest buildDrawerRequest(CabinetRequest req) {
        return DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build();
    }

    /**
     * Applies default material assumptions for the cabinet before cabinet-specific post-processing.
     *
     * <p>Default behaviour is intentionally conservative and matches the historical contract of kitchen preparers:
     * corpus = CHIPBOARD 18mm, front board = 18mm unless a subtype explicitly overrides this method.</p>
     */
    protected void applyMaterialDefaults(CabinetRequest req) {
        req.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        req.getMaterialRequest().setBoxBoardThickness(18);
        req.getMaterialRequest().setFrontBoardThickness(18);
    }

    /**
     * Cabinet-specific extra setup not expressible via other hooks (e.g. zeroing shelf count, setting additional
     * flags).
     */
    protected void additionalPreparations(CabinetRequest req) {
    }
}
