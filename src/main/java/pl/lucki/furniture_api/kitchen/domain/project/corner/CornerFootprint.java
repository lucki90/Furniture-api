package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Rzut szafki na jednym poziomie narożnika.
 *
 * @param wallIndex  indeks ściany szafki
 * @param wallType   typ ściany szafki
 * @param wallEnd    koniec ściany szafki leżący w narożniku
 * @param cabinet    szafka
 * @param level      poziom narożnika
 * @param nearEdgeMm odległość bliższej krawędzi szafki (z obudową) od narożnika, wzdłuż jej ściany
 * @param farEdgeMm  odległość dalszej krawędzi szafki (z obudową) od narożnika, wzdłuż jej ściany
 * @param reachMm    zasięg szafki w głąb pomieszczenia (korpus i front)
 * @param rects      prostokąty rzutu w układzie narożnika; szafka L przy narożniku ma dodatkowo ramię B
 */
public record CornerFootprint(
        int wallIndex,
        WallTypeEnum wallType,
        WallEnd wallEnd,
        ProjectCabinetRequest cabinet,
        CornerLevel level,
        int nearEdgeMm,
        int farEdgeMm,
        int reachMm,
        List<CornerRect> rects) {

    public CornerFootprint {
        rects = List.copyOf(rects);
    }

    public String cabinetId() {
        return cabinet.getCabinetId();
    }

    public boolean isCornerCabinet() {
        return cabinet.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET;
    }

    /**
     * Szafka narożna stoi w narożniku, gdy jej bliższa krawędź leży bliżej narożnika niż jej własny zasięg.
     */
    public boolean isCornerCabinetAtCorner() {
        return isCornerCabinet() && nearEdgeMm < reachMm;
    }

    /**
     * Szafka narożna typu B: ślepy narożnik, Magic Corner albo Le Mans.
     */
    public boolean isBlindCornerCabinet() {
        CornerMechanismTypeEnum mechanism = mechanism();
        return isCornerCabinet() && mechanism != null && mechanism.isBlindType();
    }

    public boolean overlaps(CornerFootprint other) {
        return rects.stream().anyMatch(rect -> other.rects.stream().anyMatch(rect::overlaps));
    }

    CornerMechanismTypeEnum mechanism() {
        CornerCabinetRequest cornerRequest = cabinet.getCornerRequest();
        return cornerRequest != null ? cornerRequest.getMechanism() : null;
    }
}
