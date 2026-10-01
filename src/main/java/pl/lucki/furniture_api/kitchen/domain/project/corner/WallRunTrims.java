package pl.lucki.furniture_api.kitchen.domain.project.corner;

import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopRunConstraints;
import pl.lucki.furniture_api.kitchen.domain.layout.RunSpan;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Przycięcia przebiegów blatu i cokołu jednej ściany w jej narożnikach.
 *
 * @param countertop końce i wirtualne podparcia przebiegu blatu
 * @param plinth     końce przebiegu cokołu
 */
public record WallRunTrims(CountertopRunConstraints countertop, RunTrim plinth) {

    public static final WallRunTrims NONE = new WallRunTrims(CountertopRunConstraints.NONE, RunTrim.NONE);

    WallRunTrims withCountertop(WallEnd end, int wallWidthMm, int distanceFromCornerMm) {
        RunTrim trimmed = trimmed(countertop.trim(), end, wallWidthMm, distanceFromCornerMm);
        return new WallRunTrims(countertop.withTrim(trimmed), plinth);
    }

    /**
     * Wirtualne podparcie blatu od narożnika na zadanej długości (ramię szafki L sąsiedniej ściany).
     */
    WallRunTrims withCountertopSupport(WallEnd end, int wallWidthMm, int lengthFromCornerMm) {
        RunSpan support = end == WallEnd.START
                ? new RunSpan(0, lengthFromCornerMm)
                : new RunSpan(wallWidthMm - lengthFromCornerMm, wallWidthMm);
        return new WallRunTrims(countertop.withSupport(support), plinth);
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
