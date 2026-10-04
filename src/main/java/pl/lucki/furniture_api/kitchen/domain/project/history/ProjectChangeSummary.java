package pl.lucki.furniture_api.kitchen.domain.project.history;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot.CabinetSnapshot;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot.WallSnapshot;

/**
 * Podsumowania zdarzeń osi czasu liczone z wersji projektu: liczba ścian i szafek, szafki dodane i usunięte według
 * typu, cena przed i po, zmienione pola projektu oraz zmienione pola wyceny.
 */
public final class ProjectChangeSummary {

    public static final String FIELD_WALLS = "walls";
    public static final String FIELD_CABINETS = "cabinets";
    public static final String FIELD_DISCOUNT = "discountPct";
    public static final String FIELD_MANUAL_PRICE = "manualPriceOverride";
    public static final String FIELD_OFFER_NOTES = "offerNotes";

    private static final Map<String, Function<ProjectSnapshot, Object>> PROJECT_FIELDS = projectFields();

    private ProjectChangeSummary() {
    }

    /** Utworzenie projektu: stan po utworzeniu. */
    public static ProjectEventSummary created(ProjectSnapshot snapshot) {
        return ProjectEventSummary.builder()
                .wallsAfter(snapshot.wallCount())
                .cabinetsAfter(snapshot.cabinetCount())
                .totalCostAfter(snapshot.totalCost())
                .build();
    }

    /** Zapis treści projektu: różnica między wersją poprzednią i nową. */
    public static ProjectEventSummary between(ProjectSnapshot before, ProjectSnapshot after) {
        Map<String, Integer> beforeCounts = countByType(before);
        Map<String, Integer> afterCounts = countByType(after);
        Map<String, Integer> added = difference(afterCounts, beforeCounts);
        Map<String, Integer> removed = difference(beforeCounts, afterCounts);

        List<String> changedFields = new ArrayList<>();
        PROJECT_FIELDS.forEach((field, getter) -> {
            if (!Objects.equals(getter.apply(before), getter.apply(after))) {
                changedFields.add(field);
            }
        });
        if (!wallSignatures(before).equals(wallSignatures(after))) {
            changedFields.add(FIELD_WALLS);
        }
        if (added.isEmpty() && removed.isEmpty() && !cabinetSignatures(before).equals(cabinetSignatures(after))) {
            changedFields.add(FIELD_CABINETS);
        }

        return ProjectEventSummary.builder()
                .wallsBefore(before.wallCount())
                .wallsAfter(after.wallCount())
                .cabinetsBefore(before.cabinetCount())
                .cabinetsAfter(after.cabinetCount())
                .addedByType(added.isEmpty() ? null : added)
                .removedByType(removed.isEmpty() ? null : removed)
                .totalCostBefore(before.totalCost())
                .totalCostAfter(after.totalCost())
                .changedFields(changedFields)
                .build();
    }

    /** Zmienione ustawienia wyceny projektu; kwoty porównywane bez względu na skalę. */
    public static List<String> changedPricingFields(
            BigDecimal discountBefore, BigDecimal discountAfter,
            BigDecimal manualPriceBefore, BigDecimal manualPriceAfter,
            String notesBefore, String notesAfter) {
        List<String> fields = new ArrayList<>();
        if (!sameAmount(discountBefore, discountAfter)) {
            fields.add(FIELD_DISCOUNT);
        }
        if (!sameAmount(manualPriceBefore, manualPriceAfter)) {
            fields.add(FIELD_MANUAL_PRICE);
        }
        if (!Objects.equals(blankToNull(notesBefore), blankToNull(notesAfter))) {
            fields.add(FIELD_OFFER_NOTES);
        }
        return fields;
    }

    private static Map<String, Function<ProjectSnapshot, Object>> projectFields() {
        Map<String, Function<ProjectSnapshot, Object>> fields = new LinkedHashMap<>();
        fields.put("name", ProjectSnapshot::name);
        fields.put("description", snapshot -> blankToNull(snapshot.description()));
        fields.put("clientName", snapshot -> blankToNull(snapshot.clientName()));
        fields.put("clientPhone", snapshot -> blankToNull(snapshot.clientPhone()));
        fields.put("clientEmail", snapshot -> blankToNull(snapshot.clientEmail()));
        fields.put("plinthHeightMm", ProjectSnapshot::plinthHeightMm);
        fields.put("countertopThicknessMm", ProjectSnapshot::countertopThicknessMm);
        fields.put("upperFillerHeightMm", ProjectSnapshot::upperFillerHeightMm);
        fields.put("roomWidthMm", ProjectSnapshot::roomWidthMm);
        fields.put("roomDepthMm", ProjectSnapshot::roomDepthMm);
        fields.put("grainDirections", snapshot -> List.of(
                String.valueOf(snapshot.frontGrainDirection()),
                String.valueOf(snapshot.sideGrainDirection()),
                String.valueOf(snapshot.panelGrainDirection())));
        return fields;
    }

    private static Map<String, Integer> countByType(ProjectSnapshot snapshot) {
        return snapshot.walls().stream()
                .flatMap(wall -> wall.cabinets().stream())
                .collect(Collectors.groupingBy(cabinet -> String.valueOf(cabinet.cabinetType()), TreeMap::new,
                        Collectors.summingInt(cabinet -> 1)));
    }

    private static Map<String, Integer> difference(Map<String, Integer> minuend, Map<String, Integer> subtrahend) {
        Map<String, Integer> result = new TreeMap<>();
        minuend.forEach((type, count) -> {
            int delta = count - subtrahend.getOrDefault(type, 0);
            if (delta > 0) {
                result.put(type, delta);
            }
        });
        return result;
    }

    /** Ściany bez szafek i kosztów, w kolejności typów — porównanie niezależne od kolejności odczytu. */
    private static List<String> wallSignatures(ProjectSnapshot snapshot) {
        return snapshot.walls().stream()
                .map(wall -> new WallSnapshot(wall.wallType(), wall.widthMm(), wall.heightMm(), null,
                        wall.islandDepthMm(), wall.adjacentToWall(), wall.leftSidePanelEnabled(),
                        wall.rightSidePanelEnabled(), wall.backBlendaEnabled(), wall.plinthConfigJson(),
                        wall.countertopConfigJson(), List.of()).toString())
                .sorted()
                .toList();
    }

    private static List<String> cabinetSignatures(ProjectSnapshot snapshot) {
        return snapshot.walls().stream()
                .sorted(Comparator.comparing(wall -> String.valueOf(wall.wallType())))
                .flatMap(wall -> wall.cabinets().stream()
                        .map(CabinetSnapshot::withoutCosts)
                        .map(cabinet -> wall.wallType() + ":" + cabinet))
                .toList();
    }

    private static boolean sameAmount(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) {
            return left == right;
        }
        return left.compareTo(right) == 0;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
