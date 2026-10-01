package pl.lucki.furniture_api.kitchen.domain.project.corner;

/**
 * Prostokąt rzutu z góry w lokalnym układzie narożnika, w mm: {@code u} biegnie wzdłuż ściany A od narożnika,
 * {@code v} wzdłuż ściany B od narożnika.
 */
public record CornerRect(int uMin, int uMax, int vMin, int vMax) {

    /**
     * Czy prostokąty mają część wspólną o dodatniej powierzchni. Styk krawędzi nie jest kolizją.
     */
    public boolean overlaps(CornerRect other) {
        return uMin < other.uMax && uMax > other.uMin
                && vMin < other.vMax && vMax > other.vMin;
    }
}
