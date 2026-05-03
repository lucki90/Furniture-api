package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@Service
public class PantryPassageKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    @Override
    protected CabinetTypeEnum determineCabinetType(CabinetRequest req) {
        return CabinetTypeEnum.PANTRY_PASSAGE;
    }

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return req.getFrontType() == FrontTypeEnum.ONE_DOOR
                ? FrontTypeEnum.ONE_DOOR
                : FrontTypeEnum.TWO_DOORS;
    }

    @Override
    protected boolean isCoveredWithCounterTop() {
        return false;
    }

    @Override
    protected boolean needBacks() {
        return false;
    }

    @Override
    protected boolean standingOnFeet() {
        return false;
    }

    @Override
    protected void applyMaterialDefaults(CabinetRequest req) {
        MaterialRequest materialRequest = req.getMaterialRequest();
        // Pantry passage docelowo dziedziczy materiał ramy z materiału frontu,
        // ale to nadpisanie dzieje się dopiero w additionalPreparations().
        // Te domyślne wartości są więc świadomym fallbackiem na wypadek, gdyby
        // frontMaterial/frontBoardThickness nie były jeszcze ustawione.
        if (materialRequest.getBoxMaterial() == null) {
            materialRequest.setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        }
        if (materialRequest.getBoxBoardThickness() <= 0) {
            materialRequest.setBoxBoardThickness(18);
        }
        if (materialRequest.getFrontBoardThickness() <= 0) {
            materialRequest.setFrontBoardThickness(18);
        }
    }

    @Override
    protected void additionalPreparations(CabinetRequest req) {
        req.setShelfQuantity(0);
        MaterialRequest materialRequest = req.getMaterialRequest();
        if (materialRequest == null || materialRequest.getFrontMaterial() == null) {
            return;
        }
        materialRequest.setBoxMaterial(materialRequest.getFrontMaterial());
        if (materialRequest.getFrontColor() != null) {
            materialRequest.setBoxColor(materialRequest.getFrontColor());
        }
        if (materialRequest.getFrontVeneerColor() != null || req.isVarnishedFront()) {
            materialRequest.setBoxVeneerColor(materialRequest.getFrontVeneerColor());
        }
        if (materialRequest.getFrontBoardThickness() > 0) {
            materialRequest.setBoxBoardThickness(materialRequest.getFrontBoardThickness());
        }
    }
}
