package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerSegmentDto;

/**
 * Cena projektu w kategoriach wyceny, zbudowana z wyniku kalkulacji projektu ({@code calculate-all}).
 *
 * <p>Kategorie: materiały (płyty szafek, materiał dodatków, odpad arkuszy), komponenty, prace (obróbka szafek
 * i dodatków, rozkrój projektu, łączenia blatów). Suma kategorii równa się {@code totalProjectCost} kalkulacji, więc
 * zapisana cena projektu, zakładka wyceny i oferta pokazują to samo co zakładka kosztów.</p>
 *
 * @param extraItems pozycje poza szafkami (dodatki ścian, łączenia narożne) do zestawienia oferty
 */
public record ProjectCostBreakdown(
        BigDecimal materials,
        BigDecimal components,
        BigDecimal jobs,
        List<ProjectExtraCostItem> extraItems) {

    public BigDecimal total() {
        return materials.add(components).add(jobs);
    }

    public static ProjectCostBreakdown from(MultiWallCalculateResponse calculation) {
        List<ProjectExtraCostItem> extras = new ArrayList<>();
        BigDecimal materials = BigDecimal.ZERO;
        BigDecimal components = BigDecimal.ZERO;
        BigDecimal jobs = BigDecimal.ZERO;

        for (WallCalculationSummary wall : nonNull(calculation.getWalls())) {
            for (CabinetSummary cabinet : nonNull(wall.getCabinets())) {
                materials = materials.add(orZero(cabinet.getBoardCost()));
                components = components.add(orZero(cabinet.getComponentCost()));
                jobs = jobs.add(orZero(cabinet.getJobCost()));
            }
            wallExtras(wall).forEach(extras::add);
        }
        for (CornerCountertopResponse corner : nonNull(calculation.getCornerCountertops())) {
            addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.CORNER_COUNTERTOP_JOINT, null,
                    orZero(corner.getMaterialCost()),
                    sum(corner.getComponents(), ComponentDto::getTotalPrice),
                    orZero(corner.getJointCost())));
        }

        for (ProjectExtraCostItem extra : extras) {
            materials = materials.add(orZero(extra.materials()));
            components = components.add(orZero(extra.components()));
            jobs = jobs.add(orZero(extra.jobs()));
        }
        // Odpad i rozkrój liczone dla całego projektu (z płyt wszystkich szafek naraz).
        materials = materials.add(orZero(calculation.getTotalWasteCost()));
        jobs = jobs.add(sum(calculation.getGlobalCuttingJobs(), JobDto::getTotalPrice));
        return new ProjectCostBreakdown(materials, components, jobs, List.copyOf(extras));
    }

    private static List<ProjectExtraCostItem> wallExtras(WallCalculationSummary wall) {
        List<ProjectExtraCostItem> extras = new ArrayList<>();
        CountertopResponse countertop = wall.getCountertop();
        if (countertop != null && countertop.isEnabled()) {
            addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.COUNTERTOP, wall.getWallType(),
                    orZero(countertop.getTotalMaterialCost()),
                    orZero(countertop.getTotalComponentsCost()),
                    orZero(countertop.getTotalCuttingCost()).add(orZero(countertop.getTotalEdgingCost()))));
        }
        PlinthResponse plinth = wall.getPlinth();
        if (plinth != null && plinth.isEnabled()) {
            addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.PLINTH, wall.getWallType(),
                    orZero(plinth.getTotalMaterialCost()),
                    orZero(plinth.getTotalComponentsCost()),
                    orZero(plinth.getTotalCuttingCost())));
        }
        List<FillerPanelResponse> fillers = nonNull(wall.getFillerPanels());
        addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.FILLER_PANELS, wall.getWallType(),
                sum(fillers, FillerPanelResponse::getMaterialCost),
                sum(fillers, FillerPanelResponse::getComponentsCost),
                sum(fillers, FillerPanelResponse::getCuttingCost).add(sum(fillers, FillerPanelResponse::getVeneerCost))));
        List<EnclosureResponse> enclosures = nonNull(wall.getEnclosures());
        addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.ENCLOSURES, wall.getWallType(),
                sum(enclosures, EnclosureResponse::getMaterialCost),
                BigDecimal.ZERO,
                sum(enclosures, EnclosureResponse::getCuttingCost)));
        UpperFillerResponse upperFiller = wall.getUpperFiller();
        if (upperFiller != null && upperFiller.isEnabled()) {
            List<UpperFillerSegmentDto> segments = nonNull(upperFiller.getSegments());
            addIfPriced(extras, new ProjectExtraCostItem(ExtraCostKind.UPPER_FILLER, wall.getWallType(),
                    sum(segments, UpperFillerSegmentDto::getMaterialCost),
                    BigDecimal.ZERO,
                    sum(segments, UpperFillerSegmentDto::getCuttingCost)));
        }
        return extras;
    }

    private static void addIfPriced(List<ProjectExtraCostItem> extras, ProjectExtraCostItem item) {
        if (item.total().signum() > 0) {
            extras.add(item);
        }
    }

    private static <T> BigDecimal sum(Collection<T> items, Function<T, BigDecimal> value) {
        return nonNull(items).stream()
                .map(value)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static <T> List<T> nonNull(Collection<T> items) {
        return items != null ? List.copyOf(items) : List.of();
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
