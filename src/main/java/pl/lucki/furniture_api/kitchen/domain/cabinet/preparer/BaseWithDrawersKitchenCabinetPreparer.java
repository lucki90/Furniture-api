package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Preparer for BASE_WITH_DRAWERS kitchen cabinet (equal-height drawers).
 * Preserves user-supplied drawer quantity / model when present; defaults to
 * 3 drawers with ANTARO_TANDEMBOX system.
 */
@Service
public class BaseWithDrawersKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    private static final int DEFAULT_DRAWER_QUANTITY = 3;

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.DRAWER;
    }

    /**
     * Called before the original drawer request is overwritten, so the user-supplied
     * values (quantity, model, baseHdf) can still be read from {@code req}.
     */
    @Override
    protected DrawerRequest buildDrawerRequest(CabinetRequest req) {
        DrawerRequest existing = req.getDrawerRequest();
        int qty = (existing != null && existing.getDrawerQuantity() > 0)
                ? existing.getDrawerQuantity() : DEFAULT_DRAWER_QUANTITY;
        DrawerModelEnum model = (existing != null && existing.getDrawerModel() != null)
                ? existing.getDrawerModel() : DrawerModelEnum.ANTARO_TANDEMBOX;
        boolean baseHdf = existing != null && existing.isDrawerBaseHdf();
        return DrawerRequest.builder()
                .drawerQuantity(qty)
                .drawerModel(model)
                .drawerBaseHdf(baseHdf)
                .drawerFrontDetails(null)   // equal-height drawers — no custom details
                .build();
    }

    @Override
    protected void additionalPreparations(CabinetRequest req) {
        req.setShelfQuantity(0);    // no shelves in a drawer cabinet
    }
}
