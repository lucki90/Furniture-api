package pl.lucki.furniture_api.domain.board.grain;

/**
 * Jedyne miejsce rozstrzygania kierunku słoja: pole projektu → ustawienie użytkownika → {@link GrainDirections#DEFAULT}.
 *
 * <p>Każda grupa jest rozstrzygana osobno, więc projekt może nadpisać np. tylko fronty. Starsze projekty
 * i ustawienia bez pól dostają wartości domyślne.</p>
 */
public final class GrainDirectionResolver {

    private GrainDirectionResolver() {
    }

    public static GrainDirections resolve(GrainDirections projectOverride, GrainDirections userDefaults) {
        GrainDirections project = projectOverride != null ? projectOverride : new GrainDirections(null, null, null);
        GrainDirections user = userDefaults != null ? userDefaults : GrainDirections.DEFAULT;
        return new GrainDirections(
                first(project.front(), user.front(), GrainDirections.DEFAULT.front()),
                first(project.side(), user.side(), GrainDirections.DEFAULT.side()),
                first(project.panel(), user.panel(), GrainDirections.DEFAULT.panel()));
    }

    private static <T> T first(T project, T user, T fallback) {
        if (project != null) {
            return project;
        }
        return user != null ? user : fallback;
    }
}
