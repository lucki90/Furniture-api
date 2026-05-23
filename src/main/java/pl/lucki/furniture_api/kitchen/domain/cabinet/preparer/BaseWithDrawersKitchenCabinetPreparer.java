package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;

/**
 * Preparer for BASE_WITH_DRAWERS kitchen cabinet.
 *
 * <p>Supports three drawer layout schemes (see {@link DrawerLayoutTypeEnum}):</p>
 * <ul>
 *   <li>{@code EQUAL} (default) — all drawers same front height</li>
 *   <li>{@code MIXED_LOW_TOP} — 1 narrow drawer on top (141mm, per book Wasiak v.2.3 str. 40, 43) + N tall below</li>
 *   <li>{@code CUSTOM} — heights supplied via {@code drawerRequest.drawerFrontDetails}</li>
 * </ul>
 *
 * <p>Defaults to 3 drawers with ANTARO_TANDEMBOX system when not specified.</p>
 */
@Service
public class BaseWithDrawersKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    private static final int DEFAULT_DRAWER_QUANTITY = 3;

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.DRAWER;
    }

    /**
     * Called before the original drawer request is overwritten, so the user-supplied values (quantity, model, baseHdf,
     * custom heights) can still be read from {@code req}.
     */
    @Override
    protected DrawerRequest buildDrawerRequest(CabinetRequest req) {
        DrawerRequest existing = req.getDrawerRequest();
        int qty = (existing != null && existing.getDrawerQuantity() > 0)
                ? existing.getDrawerQuantity() : DEFAULT_DRAWER_QUANTITY;
        DrawerModelEnum model = (existing != null && existing.getDrawerModel() != null)
                ? existing.getDrawerModel() : DrawerModelEnum.ANTARO_TANDEMBOX;
        boolean baseHdf = existing != null && existing.isDrawerBaseHdf();

        DrawerLayoutTypeEnum layout = req.getDrawerLayoutType() != null
                ? req.getDrawerLayoutType()
                : DrawerLayoutTypeEnum.EQUAL;
        // Normalize back to the request so downstream code can read a non-null value
        req.setDrawerLayoutType(layout);

        // CUSTOM: keep user-provided heights; EQUAL/MIXED_LOW_TOP: let DrawerXFrontsStrategy compute heights itself
        List<DrawerFrontDetail> details = (layout == DrawerLayoutTypeEnum.CUSTOM && existing != null)
                ? existing.getDrawerFrontDetails()
                : null;

        return DrawerRequest.builder()
                .drawerQuantity(qty)
                .drawerModel(model)
                .drawerBaseHdf(baseHdf)
                .drawerFrontDetails(details)
                .build();
    }

    @Override
    protected void additionalPreparations(CabinetRequest req) {
        req.setShelfQuantity(0);    // no shelves in a drawer cabinet
    }
}
