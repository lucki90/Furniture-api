package pl.lucki.furniture_api.domain.job.cutting.offcut;

/**
 * Próg użyteczności zrzynki — od jakiego rozmiaru resztka arkusza jest warta odłożenia na magazyn.
 *
 * <p>Decyzja jest czysto biznesowa, nie geometryczna: zbyt mała resztka zajmuje miejsce i czas obsługi, a i tak nigdy
 * nie wraca do produkcji. Trzymamy ją w osobnym typie, żeby zmiana progu nie wymagała dotykania klasyfikatora ani
 * pakera.</p>
 *
 * <p>Obie krawędzie muszą przekroczyć próg — resztka 2000 × 40 mm ma spore pole, ale jest paskiem, z którego nic
 * sensownego nie wytniemy.</p>
 *
 * @param minWidthMm  minimalna szerokość użytecznej zrzynki w milimetrach
 * @param minHeightMm minimalna wysokość użytecznej zrzynki w milimetrach
 */
public record OffcutPolicy(int minWidthMm, int minHeightMm) {

    private static final int DEFAULT_MIN_EDGE_MM = 150;

    public OffcutPolicy {
        if (minWidthMm <= 0 || minHeightMm <= 0) {
            throw new IllegalArgumentException("Próg użyteczności zrzynki musi być dodatni, otrzymano: %d x %d"
                    .formatted(minWidthMm, minHeightMm));
        }
    }

    /** Domyślny próg 150 × 150 mm — poniżej tego rozmiaru resztka trafia do odpadu. */
    public static OffcutPolicy defaultPolicy() {
        return new OffcutPolicy(DEFAULT_MIN_EDGE_MM, DEFAULT_MIN_EDGE_MM);
    }

    /** Czy resztka o tych wymiarach jest warta zachowania; próg obowiązuje w obu orientacjach. */
    public boolean isUseful(int width, int height) {
        return fitsThreshold(width, height) || fitsThreshold(height, width);
    }

    private boolean fitsThreshold(int width, int height) {
        return width >= minWidthMm && height >= minHeightMm;
    }
}
