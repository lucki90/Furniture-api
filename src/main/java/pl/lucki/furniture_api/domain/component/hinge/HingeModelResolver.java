package pl.lucki.furniture_api.domain.component.hinge;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;

/**
 * Dobiera logiczny model zestawu zawiasu na podstawie sposobu osadzenia frontu.
 */
@Component
public class HingeModelResolver {

    public static final String OVERLAY_MODEL = "BLUM_STANDARD_QUIET";
    public static final String INSET_MODEL = "BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET";
    public static final String INSET_MANUFACTURER_CODE = "71B3750";

    public String resolve(FrontMountingTypeEnum frontMountingType) {
        return frontMountingType == FrontMountingTypeEnum.INSET ? INSET_MODEL : OVERLAY_MODEL;
    }
}
