package pl.lucki.furniture_api.kitchen.domain;

import java.util.Locale;
import java.util.Optional;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

/**
 * Central naming convention for kitchen-specific price catalog entries.
 */
public final class KitchenPriceCatalogKeys {

    public static final String ENCLOSURE_BOARD_PER_M2 = "enclosure.board.m2";
    public static final String ENCLOSURE_CUTTING_PER_METER = "enclosure.cutting.m";
    public static final String FILLER_CUTTING_PER_METER = "filler.cutting.m";
    public static final String FILLER_VENEER_PER_METER = "filler.veneer.m";
    public static final String UPPER_FILLER_BOARD_PER_M2 = "upper.filler.board.m2";
    public static final String UPPER_FILLER_CUTTING_PER_METER = "upper.filler.cutting.m";
    public static final String COUNTERTOP_EDGING_PER_METER = "countertop.edging.m";
    public static final String COUNTERTOP_JOIN_BOLT_PER_PIECE = "countertop.join_bolt.pcs";
    public static final String COUNTERTOP_CORNER_STRIP_PER_PIECE = "countertop.strip.corner.pcs";
    public static final String COUNTERTOP_STRAIGHT_STRIP_PER_PIECE = "countertop.strip.straight.pcs";

    private KitchenPriceCatalogKeys() {
    }

    public static String countertopMaterialPerM2(CountertopMaterialType materialType) {
        return "countertop.material." + toKey(materialType.name()) + ".m2";
    }

    public static String countertopCuttingPerMeter(CountertopMaterialType materialType) {
        return "countertop.cutting." + toKey(materialType.name()) + ".m";
    }

    /**
     * Praca przy złączu narożnym blatów; połączenie listwą nie ma osobnej pozycji pracy (kosztuje listwa i śruby).
     */
    public static Optional<String> countertopCornerJointPerJoint(CornerJointType jointType) {
        return jointType == CornerJointType.ALUMINUM_STRIP
                ? Optional.empty()
                : Optional.of("countertop.joint." + toKey(jointType.name()) + ".per_joint");
    }

    public static String plinthMaterialPerMeter(PlinthMaterialType materialType) {
        return "plinth.material." + toKey(materialType.name()) + ".m";
    }

    public static String plinthCuttingPerCut(PlinthMaterialType materialType) {
        return "plinth.cutting." + toKey(materialType.name()) + ".per_cut";
    }

    public static BoardPriceKey boardKey(String materialCode, int thicknessMm, String colorCode) {
        return new BoardPriceKey(materialCode, thicknessMm, colorCode, false);
    }

    public static BoardPriceKey fillerBoard(String materialCode, int thicknessMm, String colorCode) {
        return boardKey(materialCode, thicknessMm, colorCode);
    }

    public static String fillerBoardDescriptor(String materialCode, int thicknessMm, String colorCode) {
        return "board:" + materialCode + ":" + thicknessMm + ":" + colorCode;
    }

    private static String toKey(String enumName) {
        return enumName.toLowerCase(Locale.ROOT);
    }
}
