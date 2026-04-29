package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Nominal cargo mechanism widths with tolerated cabinet-width ranges.
 * Used to pick the nearest standard mechanism for a continuous cabinet width
 * in the 150-600mm range.
 */
public enum CargoMechanismWidthProfile {
    WIDTH_150(150, 150, 200),
    WIDTH_200(200, 200, 300),
    WIDTH_300(300, 300, 400),
    WIDTH_400(400, 400, 500),
    WIDTH_500(500, 500, 600),
    WIDTH_600(600, 600, 600);

    private static final int NEAR_EDGE_TIGHT_THRESHOLD_MM = 5;
    private static final int NEAR_EDGE_LOOSE_THRESHOLD_MM = 10;
    private static final int NEAR_EDGE_TIGHT_PENALTY = 10;
    private static final int NEAR_EDGE_LOOSE_PENALTY = 5;

    private final int nominalWidthMm;
    private final int minWidthMm;
    private final int maxWidthMm;

    CargoMechanismWidthProfile(int nominalWidthMm, int minWidthMm, int maxWidthMm) {
        this.nominalWidthMm = nominalWidthMm;
        this.minWidthMm = minWidthMm;
        this.maxWidthMm = maxWidthMm;
    }

    public int getNominalWidthMm() {
        return nominalWidthMm;
    }

    public int getMinWidthMm() {
        return minWidthMm;
    }

    public int getMaxWidthMm() {
        return maxWidthMm;
    }

    public boolean supportsWidth(int widthMm) {
        return widthMm >= minWidthMm && widthMm <= maxWidthMm;
    }

    public String toModelCode(CargoBrandEnum brand, int drawerQuantity) {
        return brand.name() + "_" + nominalWidthMm + "_" + drawerQuantity;
    }

    public static boolean isNominalWidth(int widthMm) {
        for (CargoMechanismWidthProfile candidate : values()) {
            if (candidate.nominalWidthMm == widthMm) {
                return true;
            }
        }
        return false;
    }

    public static CargoMechanismWidthProfile pickForWidth(int widthMm) {
        CargoMechanismWidthProfile bestCandidate = null;
        int bestScore = Integer.MAX_VALUE;

        for (CargoMechanismWidthProfile candidate : values()) {
            if (!candidate.supportsWidth(widthMm)) {
                continue;
            }

            int score = Math.abs(candidate.nominalWidthMm - widthMm)
                    + candidate.penaltyIfNearEdge(widthMm);
            if (bestCandidate == null || score < bestScore
                    || (score == bestScore && candidate.nominalWidthMm < bestCandidate.nominalWidthMm)) {
                bestCandidate = candidate;
                bestScore = score;
            }
        }

        if (bestCandidate != null) {
            return bestCandidate;
        }

        if (widthMm < WIDTH_150.minWidthMm) {
            return WIDTH_150;
        }
        return WIDTH_600;
    }

    private int penaltyIfNearEdge(int widthMm) {
        int distanceToNearestEdge = Math.min(
                Math.abs(widthMm - minWidthMm),
                Math.abs(maxWidthMm - widthMm));
        if (distanceToNearestEdge <= NEAR_EDGE_TIGHT_THRESHOLD_MM) {
            return NEAR_EDGE_TIGHT_PENALTY;
        }
        if (distanceToNearestEdge <= NEAR_EDGE_LOOSE_THRESHOLD_MM) {
            return NEAR_EDGE_LOOSE_PENALTY;
        }
        return 0;
    }
}
