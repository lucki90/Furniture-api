package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.domain.document.pdf.OfferCabinetItem;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Wiersze zestawienia oferty: szafki i pozycje poza szafkami (blaty, cokoły, blendy, obudowy, łączenia blatów).
 *
 * <p>Ceny są po narzutach: sumy kategorii z wyceny dzieli {@link OfferPriceAllocator} proporcjonalnie do kosztu
 * netto wszystkich wierszy, więc zestawienie sumuje się do „Sumy netto”, a klient nie widzi kosztu własnego.</p>
 */
final class OfferItemsBuilder {

    static final String EXTRAS_ZONE = "EXTRA";
    private static final String CABINET_UNIT = "szt.";
    private static final String SET_UNIT = "kpl.";

    private OfferItemsBuilder() {
    }

    static List<OfferCabinetItem> build(KitchenProjectEntity project, PricingBreakdownResponse breakdown) {
        List<KitchenCabinetPlacementEntity> placements = project.getWalls().stream()
                .flatMap(wall -> wall.getCabinetPlacements().stream())
                .toList();
        List<ProjectExtraCostItem> extras = project.getExtraCostItems() != null
                ? project.getExtraCostItems()
                : List.of();

        List<OfferPriceAllocator.CabinetCost> costs = new ArrayList<>();
        placements.forEach(cab -> costs.add(new OfferPriceAllocator.CabinetCost(
                cab.getBoardsCost(), cab.getComponentsCost(), cab.getJobsCost())));
        extras.forEach(extra -> costs.add(new OfferPriceAllocator.CabinetCost(
                extra.materials(), extra.components(), extra.jobs())));
        List<BigDecimal> prices = OfferPriceAllocator.allocate(
                costs, breakdown.getBoardsTotal(), breakdown.getComponentsTotal(), breakdown.getJobsTotal());

        List<OfferCabinetItem> items = new ArrayList<>();
        for (int index = 0; index < placements.size(); index++) {
            KitchenCabinetPlacementEntity cab = placements.get(index);
            KitchenCabinetTypeEnum type = cab.getCabinetType();
            int widthCm = (int) Math.round(cab.getWidthMm() / 10.0);
            String displayName = (type != null ? type.getClientDisplayName() : "Szafka") + " " + widthCm + " cm";
            items.add(new OfferCabinetItem(displayName, 1, zone(type), prices.get(index), CABINET_UNIT));
        }
        for (int index = 0; index < extras.size(); index++) {
            ProjectExtraCostItem extra = extras.get(index);
            items.add(new OfferCabinetItem(
                    extraName(extra), 1, EXTRAS_ZONE, prices.get(placements.size() + index), SET_UNIT));
        }
        return items;
    }

    /** Strefa wiersza: „BASE”, „UPPER” albo „FULL” (słupki i zabudowy). */
    private static String zone(KitchenCabinetTypeEnum type) {
        if (type == null) {
            return "BASE";
        }
        if (type.isUpperCabinet()) {
            return "UPPER";
        }
        if (type.isTallCabinet() || type == KitchenCabinetTypeEnum.BASE_FRIDGE
                || type == KitchenCabinetTypeEnum.BASE_FRIDGE_FREESTANDING) {
            return "FULL";
        }
        return "BASE";
    }

    private static String extraName(ProjectExtraCostItem extra) {
        String name = switch (extra.kind()) {
            case COUNTERTOP -> "Blat";
            case PLINTH -> "Cokół";
            case FILLER_PANELS -> "Blendy";
            case ENCLOSURES -> "Obudowy boczne";
            case UPPER_FILLER -> "Blenda górna";
            case CORNER_COUNTERTOP_JOINT -> "Łączenie blatów w narożniku";
        };
        return extra.wallType() != null ? name + " — " + wallName(extra.wallType()) : name;
    }

    private static String wallName(WallTypeEnum wallType) {
        return switch (wallType) {
            case MAIN -> "ściana główna";
            case LEFT -> "ściana lewa";
            case RIGHT -> "ściana prawa";
            case CORNER_LEFT -> "narożnik lewy";
            case CORNER_RIGHT -> "narożnik prawy";
            case ISLAND -> "wyspa";
        };
    }
}
