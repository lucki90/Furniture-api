package pl.lucki.furniture_api.kitchen.domain.project.corner;

import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Przycięcia przebiegów blatu i cokołu jednej ściany w jej narożnikach.
 *
 * @param countertop końce przebiegu blatu
 * @param plinth     końce przebiegu cokołu
 */
public record WallRunTrims(RunTrim countertop, RunTrim plinth) {

    public static final WallRunTrims NONE = new WallRunTrims(RunTrim.NONE, RunTrim.NONE);

    WallRunTrims withCountertop(WallEnd end, int wallWidthMm, int distanceFromCornerMm) {
        return new WallRunTrims(trimmed(countertop, end, wallWidthMm, distanceFromCornerMm), plinth);
    }

    WallRunTrims withPlinth(WallEnd end, int wallWidthMm, int distanceFromCornerMm) {
        return new WallRunTrims(countertop, trimmed(plinth, end, wallWidthMm, distanceFromCornerMm));
    }

    /**
     * Koniec przebiegu w odległości od narożnika, przeliczony na współrzędną ściany (mm od START).
     */
    private static RunTrim trimmed(RunTrim trim, WallEnd end, int wallWidthMm, int distanceFromCornerMm) {
        return end == WallEnd.START
                ? trim.withStartMm(distanceFromCornerMm)
                : trim.withEndMm(wallWidthMm - distanceFromCornerMm);
    }
}
