package pl.lucki.furniture_api.kitchen.domain.layout;

/**
 * Odcinek wzdłuż ściany, w mm od START ściany.
 *
 * @param startMm początek odcinka
 * @param endMm   koniec odcinka (większy od początku)
 */
public record RunSpan(int startMm, int endMm) {

    public RunSpan {
        if (endMm <= startMm) {
            throw new IllegalArgumentException("RunSpan end must be greater than start: " + startMm + ".." + endMm);
        }
    }
}
