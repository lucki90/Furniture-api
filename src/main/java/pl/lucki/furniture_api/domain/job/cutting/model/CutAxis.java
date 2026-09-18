package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Oś, wzdłuż której przebiega cięcie gilotynowe.
 *
 * <p>Celowo nie kopiujemy z serwisu referencyjnego odwróconej flagi {@code horizontal} — jest myląca. Nazwa mówi
 * wprost, którą współrzędną dzieli cięcie.</p>
 */
public enum CutAxis {

    /** Cięcie pionowe: dzieli strefę wzdłuż osi X (zmienia szerokość), długość rzazu = wysokość strefy. */
    SPLIT_X,

    /** Cięcie poziome: dzieli strefę wzdłuż osi Y (zmienia wysokość), długość rzazu = szerokość strefy. */
    SPLIT_Y
}
