package pl.lucki.furniture_api.kitchen.domain.project.corner;

/**
 * Waga problemu w narożniku: {@link #ERROR} blokuje kalkulację i zapis, {@link #WARNING} jest informacją.
 */
public enum CornerIssueSeverity {
    ERROR,
    WARNING
}
