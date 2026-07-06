package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import lombok.experimental.UtilityClass;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@UtilityClass
class VarnishedFrontMaterialValidator {

    static final String MSG_FRONT_MATERIAL_NULL =
            "ex.front.material.required|frontMaterial=null";
    static final String MSG_FRONT_MATERIAL_WRONG = "ex.front.material.mdf.required|frontMaterial=%s";

    static void validate(CabinetRequest request, List<String> errors) {
        if (!request.isVarnishedFront()) {
            return;
        }
        if (request.getMaterialRequest() == null || request.getMaterialRequest().getFrontMaterial() == null) {
            errors.add(MSG_FRONT_MATERIAL_NULL);
        } else if (!Objects.equals(request.getMaterialRequest().getFrontMaterial(), MaterialCode.BOARD_MDF)) {
            errors.add(String.format(MSG_FRONT_MATERIAL_WRONG, request.getMaterialRequest().getFrontMaterial()));
        }
    }
}
