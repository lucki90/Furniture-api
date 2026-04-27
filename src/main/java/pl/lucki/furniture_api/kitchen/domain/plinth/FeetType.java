package pl.lucki.furniture_api.kitchen.domain.plinth;

/**
 * Model nóżek kuchennych wraz z zakresem regulacji.
 * W projekcie użytkownik ustawia docelową wysokość cokołu/nóżek,
 * a enum reprezentuje dobrany model komponentu.
 */
public enum FeetType {
    FEET_100(100, 90, 120),
    FEET_120(120, 100, 140),
    FEET_150(150, 130, 170);

    private static final int NEAR_EDGE_TIGHT_THRESHOLD_MM = 5;
    private static final int NEAR_EDGE_LOOSE_THRESHOLD_MM = 10;
    private static final int NEAR_EDGE_TIGHT_PENALTY = 10;
    private static final int NEAR_EDGE_LOOSE_PENALTY = 5;

    private final int nominalHeightMm;
    private final int minHeightMm;
    private final int maxHeightMm;

    FeetType(int nominalHeightMm, int minHeightMm, int maxHeightMm) {
        this.nominalHeightMm = nominalHeightMm;
        this.minHeightMm = minHeightMm;
        this.maxHeightMm = maxHeightMm;
    }

    public int getFeetHeightMm() {
        return nominalHeightMm;
    }

    /**
     * @deprecated use canonical plinth height from request/response (`heightMm` / `plinthHeightMm`);
     * this method only returns the nominal height of the selected leg model.
     */
    @Deprecated
    public int getPlinthHeightMm() {
        return nominalHeightMm;
    }

    public int getNominalHeightMm() {
        return nominalHeightMm;
    }

    public int getMinHeightMm() {
        return minHeightMm;
    }

    public int getMaxHeightMm() {
        return maxHeightMm;
    }

    public boolean supportsHeight(int heightMm) {
        return heightMm >= minHeightMm && heightMm <= maxHeightMm;
    }

    public static FeetType pickForHeight(int heightMm) {
        FeetType bestCandidate = null;
        int bestScore = Integer.MAX_VALUE;

        for (FeetType candidate : values()) {
            if (!candidate.supportsHeight(heightMm)) {
                continue;
            }

            int score = Math.abs(candidate.nominalHeightMm - heightMm)
                    + candidate.penaltyIfNearEdge(heightMm);
            if (bestCandidate == null || score < bestScore
                    || (score == bestScore && candidate.nominalHeightMm < bestCandidate.nominalHeightMm)) {
                bestCandidate = candidate;
                bestScore = score;
            }
        }

        if (bestCandidate != null) {
            return bestCandidate;
        }

        if (heightMm < FEET_100.minHeightMm) {
            return FEET_100;
        }
        return FEET_150;
    }

    private int penaltyIfNearEdge(int heightMm) {
        int distanceToNearestEdge = Math.min(
                Math.abs(heightMm - minHeightMm),
                Math.abs(maxHeightMm - heightMm));
        if (distanceToNearestEdge <= NEAR_EDGE_TIGHT_THRESHOLD_MM) {
            return NEAR_EDGE_TIGHT_PENALTY;
        }
        if (distanceToNearestEdge <= NEAR_EDGE_LOOSE_THRESHOLD_MM) {
            return NEAR_EDGE_LOOSE_PENALTY;
        }
        return 0;
    }
}
