package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing the status of a kitchen project.
 * Workflow: DRAFT -> OFFER_SENT -> ACCEPTED -> IN_PRODUCTION -> IN_INSTALLATION -> COMPLETED
 *                                                            -> COMPLETED (bez montazu)
 * CANCELLED moze byc osiagniety z: DRAFT, OFFER_SENT, ACCEPTED
 */
@AllArgsConstructor
@Getter
public enum ProjectStatusEnum {
    DRAFT("Szkic"),
    OFFER_SENT("Oferta wysłana"),
    ACCEPTED("Zaakceptowany"),
    IN_PRODUCTION("W produkcji"),
    IN_INSTALLATION("W montażu"),
    COMPLETED("Zakończony"),
    CANCELLED("Anulowany");

    private final String description;

    /**
     * Sprawdza czy projekt w tym statusie jest w stanie końcowym (nie można go dalej zmienić).
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    /**
     * Sprawdza czy projekt w tym statusie jest edytowalny (można zmieniać strukturę).
     * Przygotowane pod przyszłe blokady edycji.
     */
    public boolean isEditable() {
        return this == DRAFT;
    }

    /**
     * Sprawdza czy ceny w tym statusie są zamrożone.
     * Przygotowane pod przyszłe blokady cen.
     */
    public boolean isPriceFrozen() {
        return this == ACCEPTED || this == IN_PRODUCTION || this == IN_INSTALLATION || this == COMPLETED;
    }
}
