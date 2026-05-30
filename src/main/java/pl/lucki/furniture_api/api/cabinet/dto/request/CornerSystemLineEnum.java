package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Manufacturer "line" (front-width family) for Type B corner systems (Le Mans, Magic Corner).
 *
 * <p>Each line carries the minimum active-front width (Y-min from the manufacturer grid). Different systems allow
 * different subsets of lines:</p>
 * <ul>
 *   <li>Magic Corner Comfort: LINE_450/500/550/600 (Y-min 446/496/546/596)</li>
 *   <li>Magic Corner Standard: LINE_400/450/500/550 (Y-min 396/446/496/546); LINE_600 only with soft warning
 *       (ambiguous "min. 730 dla frontu 600mm" — _cabinets_doc/07 §15.2)</li>
 *   <li>Le Mans I/II: LINE_400/450/550 (cabinet-width grid 900/1000 mapped to front line)</li>
 * </ul>
 *
 * <p>Nullable on the request — null means "line not specified" (validator falls back to the system's minimum Y-min).
 * _cabinets_doc/07-corner-systems-manufacturer-reference.md §5–§7, §10.3, §11.</p>
 */
public enum CornerSystemLineEnum {

    LINE_400(396),
    LINE_450(446),
    LINE_500(496),
    LINE_550(546),
    LINE_600(596);

    private final int minFrontWidthMm;

    CornerSystemLineEnum(int minFrontWidthMm) {
        this.minFrontWidthMm = minFrontWidthMm;
    }

    /**
     * @return minimum active-front width (Y-min) in millimetres for this line
     */
    public int getMinFrontWidthMm() {
        return minFrontWidthMm;
    }
}
