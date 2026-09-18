package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Formatka ułożona na konkretnym arkuszu — wynik pracy packera.
 *
 * <p>Punkt {@code (x, y)} to lewy dolny róg formatki w układzie arkusza, liczony w milimetrach. Wymiary
 * {@link #width()} i {@link #height()} są już po ewentualnym obrocie, więc rysunek arkusza nie musi znać flagi
 * {@link #rotated()} — służy ona wyłącznie do opisu produkcyjnego („formatka obrócona względem słoja”).</p>
 *
 * @param panel   formatka źródłowa w orientacji, w jakiej trafiła na wejście silnika
 * @param x       odległość lewej krawędzi od lewej krawędzi arkusza w milimetrach
 * @param y       odległość dolnej krawędzi od dolnej krawędzi arkusza w milimetrach
 * @param rotated czy formatka została obrócona o 90° względem orientacji wejściowej
 */
public record PanelPlacement(PanelSpec panel, int x, int y, boolean rotated) {

    public PanelPlacement {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Pozycja formatki nie może być ujemna, otrzymano: (%d, %d)"
                    .formatted(x, y));
        }
    }

    public int width() {
        return rotated ? panel.height() : panel.width();
    }

    public int height() {
        return rotated ? panel.width() : panel.height();
    }

    public int right() {
        return x + width();
    }

    public int top() {
        return y + height();
    }

    public long area() {
        return panel.area();
    }

    public String boardRef() {
        return panel.boardRef();
    }

    public String label() {
        return panel.label();
    }

    /** Sprawdza, czy dwie ułożone formatki nachodzą na siebie; stykanie się krawędziami nie jest nakładaniem. */
    public boolean overlaps(PanelPlacement other) {
        return x < other.right() && other.x() < right()
                && y < other.top() && other.y() < top();
    }
}
