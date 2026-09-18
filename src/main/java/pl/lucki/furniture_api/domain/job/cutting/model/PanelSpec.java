package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Formatka wejściowa silnika rozkroju — pojedynczy prostokąt do wycięcia z arkusza.
 *
 * <p>Zastępuje wcześniejszy {@code Rectangle} z algorytmu półkowego. Różnica jest taka, że formatka niesie teraz
 * referencję do płyty źródłowej ({@code boardRef}) i etykietę ({@code label}), dzięki czemu gotowy rozkrój da się
 * odwzorować w BOM i na rysunku arkusza bez dodatkowego mapowania po wymiarach.</p>
 *
 * @param width     szerokość formatki w milimetrach, zawsze dodatnia
 * @param height    wysokość formatki w milimetrach, zawsze dodatnia
 * @param rotatable czy wolno obrócić formatkę o 90°; {@code false} dla płyt wrażliwych na kierunek słoja
 * @param boardRef  klucz techniczny płyty źródłowej, używany do powiązania z pozycją w BOM
 * @param label     etykieta czytelna dla człowieka, pokazywana na rysunku arkusza
 */
public record PanelSpec(int width, int height, boolean rotatable, String boardRef, String label) {

    public PanelSpec {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Wymiary formatki muszą być dodatnie, otrzymano: %d x %d"
                    .formatted(width, height));
        }
    }

    /** Pole formatki w mm²; typ {@code long}, bo sumy pól dla całego projektu przekraczają zakres {@code int}. */
    public long area() {
        return (long) width * height;
    }

    public int maxSide() {
        return Math.max(width, height);
    }

    public int minSide() {
        return Math.min(width, height);
    }

    /**
     * Zwraca tę samą formatkę z zamienionymi bokami.
     *
     * <p>Nie sprawdzamy tutaj flagi {@code rotatable} — decyzję o dopuszczalności obrotu podejmuje packer, a ta metoda
     * jest wyłącznie przeliczeniem wymiarów.</p>
     */
    public PanelSpec rotated() {
        return new PanelSpec(height, width, rotatable, boardRef, label);
    }
}
