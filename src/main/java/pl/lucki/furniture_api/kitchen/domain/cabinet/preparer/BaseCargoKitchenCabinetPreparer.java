package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;

/**
 * Preparer for BASE_CARGO cabinets.
 */
@Service
public class BaseCargoKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    private static final int DEFAULT_DRAWER_QUANTITY = 3;
    private static final DrawerModelEnum DEFAULT_DRAWER_MODEL = DrawerModelEnum.ANTARO_TANDEMBOX;

    @Override
    protected CabinetTypeEnum determineCabinetType(CabinetRequest req) {
        return CabinetTypeEnum.CARGO;
    }

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return cargoVariant(req) == CargoVariantEnum.DRAWERS
                ? FrontTypeEnum.CARGO_DRAWERS
                : FrontTypeEnum.ONE_DOOR;
    }

    @Override
    protected DrawerRequest buildDrawerRequest(CabinetRequest req) {
        DrawerRequest existing = req.getDrawerRequest();
        int qty = existing != null && existing.getDrawerQuantity() > 0
                ? existing.getDrawerQuantity()
                : DEFAULT_DRAWER_QUANTITY;
        boolean baseHdf = existing != null && existing.isDrawerBaseHdf();

        if (cargoVariant(req) != CargoVariantEnum.DRAWERS) {
            return DrawerRequest.builder()
                    .drawerQuantity(qty)
                    .drawerModel(null)
                    .drawerBaseHdf(baseHdf)
                    .drawerFrontDetails(null)
                    .build();
        }

        DrawerModelEnum model = existing != null && existing.getDrawerModel() != null
                ? existing.getDrawerModel()
                : DEFAULT_DRAWER_MODEL;

        return DrawerRequest.builder()
                .drawerQuantity(qty)
                .drawerModel(model)
                .drawerBaseHdf(baseHdf)
                .drawerFrontDetails(null)
                .build();
    }

    @Override
    protected void additionalPreparations(CabinetRequest req) {
        req.setShelfQuantity(0);
        if (req.getCargoBrand() == null) {
            req.setCargoBrand(CargoBrandEnum.defaultBrand());
        }
    }

    private CargoVariantEnum cargoVariant(CabinetRequest req) {
        return req.getCargoVariant() != null ? req.getCargoVariant() : CargoVariantEnum.MECHANISM;
    }
}
