package pl.lucki.furniture_api.kitchen.domain;

import java.util.List;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

/**
 * Central list of named price catalog entries required by the kitchen module.
 */
public final class KitchenPriceCatalogRequirements {

    private KitchenPriceCatalogRequirements() {
    }

    public static List<String> requiredNamedEntries() {
        return List.of(
                KitchenPriceCatalogKeys.countertopMaterialPerM2(CountertopMaterialType.LAMINATE),
                KitchenPriceCatalogKeys.countertopMaterialPerM2(CountertopMaterialType.SOLID_WOOD),
                KitchenPriceCatalogKeys.countertopMaterialPerM2(CountertopMaterialType.STONE),
                KitchenPriceCatalogKeys.countertopMaterialPerM2(CountertopMaterialType.QUARTZ_COMPOSITE),
                KitchenPriceCatalogKeys.countertopMaterialPerM2(CountertopMaterialType.COMPACT),
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(CountertopMaterialType.LAMINATE),
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(CountertopMaterialType.SOLID_WOOD),
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(CountertopMaterialType.STONE),
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(CountertopMaterialType.QUARTZ_COMPOSITE),
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(CountertopMaterialType.COMPACT),
                KitchenPriceCatalogKeys.COUNTERTOP_EDGING_PER_METER,
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(PlinthMaterialType.PVC),
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(PlinthMaterialType.MDF_LAMINATED),
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(PlinthMaterialType.ALUMINUM),
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(PlinthMaterialType.CHIPBOARD),
                KitchenPriceCatalogKeys.plinthCuttingPerCut(PlinthMaterialType.MDF_LAMINATED),
                KitchenPriceCatalogKeys.plinthCuttingPerCut(PlinthMaterialType.CHIPBOARD),
                KitchenPriceCatalogKeys.ENCLOSURE_BOARD_PER_M2,
                KitchenPriceCatalogKeys.ENCLOSURE_CUTTING_PER_METER,
                KitchenPriceCatalogKeys.FILLER_CUTTING_PER_METER,
                KitchenPriceCatalogKeys.FILLER_VENEER_PER_METER,
                KitchenPriceCatalogKeys.UPPER_FILLER_BOARD_PER_M2,
                KitchenPriceCatalogKeys.UPPER_FILLER_CUTTING_PER_METER
        );
    }
}
