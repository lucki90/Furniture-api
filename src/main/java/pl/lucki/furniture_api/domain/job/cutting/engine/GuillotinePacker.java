package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.CutSegment;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Układa formatki na <b>jednym</b> arkuszu cięciem gilotynowym, zgodnie z zadaną heurystyką.
 *
 * <p>Packer nie utrzymuje osobnej listy wolnych prostokątów — pracuje na drzewie cięć, gdzie wolny prostokąt to po
 * prostu liść bez formatki. Dzięki temu rozkrój jest gilotynowy z konstrukcji: nie da się wygenerować układu, którego
 * piła formatowa nie wykona.</p>
 *
 * <p>Każda formatka kosztuje najwyżej dwa cięcia: pierwsze odcina resztę wzdłuż osi wskazanej przez
 * {@link SplitPolicy}, drugie wzdłuż osi przeciwnej. Gdy reszta po którejś stronie nie przekracza grubości rzazu,
 * cięcia nie wykonujemy — pasek materiału zostaje przy formatce jako naddatek zajętego liścia, bo odcięcie go
 * kosztowałoby więcej materiału, niż wynosi sam pasek.</p>
 *
 * <p>Klasa jest bezstanowa: całe państwo pakowania żyje w zmiennych lokalnych {@link #pack}, więc jedną instancję
 * można bezpiecznie współdzielić między wątkami i heurystykami.</p>
 */
public class GuillotinePacker {

    /**
     * Pakuje formatki na jeden arkusz.
     *
     * @param sheet     arkusz źródłowy; pod uwagę brane są wyłącznie jego wymiary i klucz materiałowy
     * @param panels    formatki do ułożenia, w dowolnej kolejności — porządek ustala {@link SortPolicy}
     * @param kerfMm    grubość rzazu w milimetrach
     * @param heuristic komplet polityk sterujących układaniem
     * @return rozkrój arkusza wraz z formatkami, które się na nim nie zmieściły
     */
    public SheetPackingResult pack(StockSheetSpec sheet, List<PanelSpec> panels, int kerfMm,
                                   PackingHeuristic heuristic) {
        CutNode root = CutNode.root(sheet.width(), sheet.height());
        List<FreeZone> zones = new ArrayList<>();
        zones.add(new FreeZone(root, 0));

        List<PanelPlacement> placements = new ArrayList<>();
        List<PanelSpec> unplaced = new ArrayList<>();

        for (PanelSpec panel : heuristic.sortPolicy().sort(panels)) {
            Candidate candidate = findBestZone(zones, panel, heuristic.freeRectPolicy());
            if (candidate == null) {
                unplaced.add(panel);
                continue;
            }
            placements.add(place(zones, candidate, panel, kerfMm, heuristic.splitPolicy()));
        }

        List<CutSegment> cuts = new ArrayList<>();
        root.collectCuts(cuts);
        return new SheetPackingResult(new SheetLayout(sheet, root, placements, cuts, kerfMm), unplaced);
    }

    /**
     * Wybiera strefę i orientację o najlepszej ocenie polityki.
     *
     * <p>Remisy wygrywa kandydat znaleziony wcześniej, a orientacja pierwotna jest sprawdzana przed obróconą — przy
     * równym dopasowaniu formatka zostaje więc zgodna ze słojem.</p>
     *
     * @return najlepszy kandydat albo {@code null}, gdy formatka nie mieści się w żadnej wolnej strefie
     */
    private Candidate findBestZone(List<FreeZone> zones, PanelSpec panel, FreeRectPolicy policy) {
        Candidate best = null;
        for (int index = 0; index < zones.size(); index++) {
            CutNode zone = zones.get(index).node();
            best = betterCandidate(best, evaluate(zone, index, panel.width(), panel.height(), false, policy));
            if (isRotationUseful(panel)) {
                best = betterCandidate(best, evaluate(zone, index, panel.height(), panel.width(), true, policy));
            }
        }
        return best;
    }

    private Candidate evaluate(CutNode zone, int index, int panelWidth, int panelHeight, boolean rotated,
                               FreeRectPolicy policy) {
        if (!zone.fits(panelWidth, panelHeight)) {
            return null;
        }
        return new Candidate(index, rotated, policy.score(zone, panelWidth, panelHeight));
    }

    private Candidate betterCandidate(Candidate current, Candidate other) {
        if (other == null) {
            return current;
        }
        return current == null || other.score() < current.score() ? other : current;
    }

    /** Obrót ma sens tylko dla formatki, która na niego pozwala i faktycznie zmienia przy nim wymiary. */
    private boolean isRotationUseful(PanelSpec panel) {
        return panel.rotatable() && panel.width() != panel.height();
    }

    /** Wykonuje cięcia oddzielające formatkę od reszty strefy, zajmuje powstały liść i aktualizuje listę wolnych stref. */
    private PanelPlacement place(List<FreeZone> zones, Candidate candidate, PanelSpec panel, int kerfMm,
                                 SplitPolicy splitPolicy) {
        FreeZone chosen = zones.remove(candidate.zoneIndex());
        int panelWidth = candidate.rotated() ? panel.height() : panel.width();
        int panelHeight = candidate.rotated() ? panel.width() : panel.height();

        CutAxis firstAxis = splitPolicy.firstAxis(chosen.node(), panelWidth, panelHeight);
        List<FreeZone> created = new ArrayList<>();

        CutNode target = carve(chosen.node(), firstAxis, panelWidth, panelHeight, kerfMm, chosen.depth(), created);
        int depth = target == chosen.node() ? chosen.depth() : chosen.depth() + 1;
        target = carve(target, opposite(firstAxis), panelWidth, panelHeight, kerfMm, depth, created);

        zones.addAll(candidate.zoneIndex(), created);

        PanelPlacement placement = new PanelPlacement(panel, target.x(), target.y(), candidate.rotated());
        target.occupy(placement);
        return placement;
    }

    /**
     * Odcina resztę strefy wzdłuż jednej osi i zwraca strefę, w której zostaje formatka.
     *
     * <p>Gdy reszta nie przekracza grubości rzazu, cięcia nie ma — strefa wraca nietknięta, a pasek materiału zostaje
     * naddatkiem przy formatce.</p>
     */
    private CutNode carve(CutNode zone, CutAxis axis, int panelWidth, int panelHeight, int kerfMm, int depth,
                          List<FreeZone> created) {
        boolean alongX = axis == CutAxis.SPLIT_X;
        int span = alongX ? zone.width() : zone.height();
        int offset = alongX ? panelWidth : panelHeight;
        if (span - offset <= kerfMm) {
            return zone;
        }
        zone.split(axis, offset, kerfMm, depth);
        created.add(new FreeZone(zone.second(), depth + 1));
        return zone.first();
    }

    private CutAxis opposite(CutAxis axis) {
        return axis == CutAxis.SPLIT_X ? CutAxis.SPLIT_Y : CutAxis.SPLIT_X;
    }

    /** Wolny liść drzewa wraz z głębokością, na jakiej powstał — głębokość trafia do opisu kolejnego cięcia. */
    private record FreeZone(CutNode node, int depth) {
    }

    /** Rozważane ułożenie formatki: która strefa, w jakiej orientacji i jak dobre jest dopasowanie. */
    private record Candidate(int zoneIndex, boolean rotated, long score) {
    }
}
