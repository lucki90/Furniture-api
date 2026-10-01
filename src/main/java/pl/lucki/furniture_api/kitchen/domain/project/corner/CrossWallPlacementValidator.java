package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Walidacja szafek przez granice ścian: narożniki wyznaczone z typów ścian i pozycje z requestu.
 *
 * <p>Pierwszy błąd narożnika ({@link CornerIssueSeverity#ERROR}) przerywa kalkulację i zapis jako
 * {@link KitchenLayoutException} ze stabilnym kodem i argumentami (HTTP 422). Ostrzeżenia wracają jako
 * {@link LayoutWarningResponse}. Backend nie przelicza pozycji — układ (także auto-przesunięcie ściany dostawionej)
 * liczy frontend.</p>
 */
@Component
@RequiredArgsConstructor
public class CrossWallPlacementValidator {

    private final WallTopologyResolver topologyResolver;
    private final CornerIssueDetector issueDetector;

    /**
     * @param walls    ściany projektu w kolejności requestu
     * @param hints    przysłane połączenia ścian (tylko podpowiedź sposobu łączenia blatu) albo {@code null}
     * @param settings ustawienia geometrii narożnika z ustawień użytkownika
     * @throws KitchenLayoutException dla kolizji szafek z dwóch ścian albo dwóch szafek narożnych w narożniku
     */
    public CrossWallValidationResult validate(
            List<ProjectWallRequest> walls,
            @Nullable List<WallConnectionRequest> hints,
            CornerGeometrySettings settings) {
        WallTopology topology = topologyResolver.resolve(walls, hints);
        List<CornerIssue> issues = issueDetector.detect(walls, topology, settings);

        issues.stream()
                .filter(CornerIssue::isError)
                .findFirst()
                .ifPresent(error -> {
                    throw KitchenLayoutException.cornerConflict(error.code(), error.arguments());
                });

        List<LayoutWarningResponse> warnings = issues.stream()
                .map(issue -> LayoutWarningResponse.builder()
                        .code(issue.code())
                        .arguments(issue.arguments())
                        .build())
                .toList();
        return new CrossWallValidationResult(topology, warnings);
    }
}
