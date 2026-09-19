package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Rozkłada zbiór formatek na <b>wiele</b> arkuszy, biorąc materiał ze skończonej i niejednorodnej puli.
 *
 * <p>Pętla jest celowo prosta: bierzemy pierwszy dostępny arkusz z puli, oddajemy mu wszystkie pozostałe formatki,
 * a te, które się nie zmieściły, wracają na kolejny arkusz. Kolejność puli jest <b>decyzją dostawcy arkuszy</b>, nie
 * packera — to tam zapada wybór, czy najpierw zużyć zrzynki, czy pełne formaty handlowe.</p>
 *
 * <p>Arkusz, na którym nie zmieściła się ani jedna z pozostałych formatek, nie trafia do wyniku i jednocześnie kończy
 * użycie <b>całego</b> swojego typu: przy tych samych formatkach kolejna sztuka tego samego formatu da dokładnie taki
 * sam pusty rozkrój, więc nie ma czego próbować. Dzięki temu pula kurczy się w każdym obrocie i pętla zawsze się
 * kończy — nawet gdy formatka jest większa od każdego arkusza.</p>
 *
 * <p>Klasa jest bezstanowa, tak jak {@link GuillotinePacker}: cały stan pakowania żyje w zmiennych lokalnych
 * {@link #pack}, więc jedną instancję można bezpiecznie współdzielić między wątkami i heurystykami.</p>
 */
public class MultiSheetPacker {

    private final GuillotinePacker packer;

    public MultiSheetPacker() {
        this(new GuillotinePacker());
    }

    public MultiSheetPacker(GuillotinePacker packer) {
        this.packer = packer;
    }

    /**
     * Rozkłada formatki na kolejne arkusze aż do wyczerpania formatek albo puli materiału.
     *
     * @param pool      dostępne arkusze wraz z liczbą sztuk, w kolejności preferencji użycia
     * @param panels    formatki do ułożenia, w dowolnej kolejności — porządek ustala polityka sortowania heurystyki
     * @param kerfMm    grubość rzazu w milimetrach
     * @param heuristic komplet polityk sterujących układaniem, ten sam dla wszystkich arkuszy
     * @return rozkroje kolejnych arkuszy wraz z formatkami, dla których zabrakło materiału
     */
    public MultiSheetPackingResult pack(List<StockSheetSpec> pool, List<PanelSpec> panels, int kerfMm,
                                        PackingHeuristic heuristic) {
        List<StockSheetSpec> available = new ArrayList<>(pool);
        List<PanelSpec> remaining = new ArrayList<>(panels);
        List<SheetLayout> layouts = new ArrayList<>();

        while (!remaining.isEmpty() && !available.isEmpty()) {
            StockSheetSpec sheet = available.get(0);
            SheetPackingResult result = packer.pack(sheet, remaining, kerfMm, heuristic);

            if (result.layout().isEmpty()) {
                available.remove(0);
                continue;
            }
            layouts.add(result.layout());
            remaining = new ArrayList<>(result.unplaced());
            consumeOneSheet(available, sheet);
        }
        return new MultiSheetPackingResult(layouts, remaining);
    }

    /**
     * Zdejmuje z puli jedną sztukę zużytego arkusza.
     *
     * <p>Ostatnia sztuka znika z puli w całości, bo {@link StockSheetSpec} nie dopuszcza zerowej liczby sztuk —
     * arkusz niedostępny wyrażamy brakiem wpisu, a nie wpisem z zerem.</p>
     */
    private void consumeOneSheet(List<StockSheetSpec> available, StockSheetSpec sheet) {
        if (sheet.count() == 1) {
            available.remove(0);
            return;
        }
        available.set(0, sheet.withCount(sheet.count() - 1));
    }
}
