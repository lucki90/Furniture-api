package pl.lucki.furniture_api.domain.job.cutting.model;

import java.util.List;

/**
 * Węzeł drzewa cięć gilotynowych — jednocześnie prostokątna strefa arkusza i historia jej podziału.
 *
 * <p>W tym modelu struktura wolnych prostokątów <b>jest</b> drzewem cięć: nie trzymamy osobno listy wolnych miejsc
 * i osobno listy rzazów, bo każdy wolny prostokąt to po prostu liść, który powstał z konkretnych cięć. Dzięki temu
 * rozkrój jest gilotynowy z konstrukcji, a nie dzięki dodatkowej weryfikacji po fakcie.</p>
 *
 * <p>Węzeł jest mutowalny (świadomie nie jest rekordem), bo packer buduje drzewo przyrostowo: liść najpierw jest
 * wolny, potem albo zostaje podzielony na dwie strefy, albo zajęty przez formatkę.</p>
 *
 * <p>Cała arytmetyka rzazu żyje w metodzie {@link #split(CutAxis, int, int, int)} — packer podaje tylko odległość
 * linii cięcia, a węzeł pilnuje, żeby strefy potomne i pas rzazu nie nachodziły na siebie ani nie wychodziły poza
 * strefę dzieloną.</p>
 */
public final class CutNode {

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private CutSegment cut;
    private CutNode first;
    private CutNode second;
    private PanelPlacement placement;

    private CutNode(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Strefa musi mieć dodatnie wymiary, otrzymano: %d x %d"
                    .formatted(width, height));
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Korzeń drzewa — cała powierzchnia arkusza jako jedna wolna strefa. */
    public static CutNode root(int width, int height) {
        return new CutNode(0, 0, width, height);
    }

    /**
     * Dzieli wolny liść jednym cięciem gilotynowym przechodzącym przez całą strefę.
     *
     * <p>Pas rzazu leży między strefami potomnymi: pierwsza strefa ma rozmiar {@code offset}, po niej znika
     * {@code kerfMm} materiału, a reszta trafia do drugiej strefy. Gdy po odjęciu rzazu nie zostaje nic, drugiej
     * strefy nie tworzymy — samo cięcie i tak się odbyło i liczy się do długości rzazu.</p>
     *
     * @param axis   oś cięcia: {@link CutAxis#SPLIT_X} dzieli szerokość, {@link CutAxis#SPLIT_Y} wysokość
     * @param offset rozmiar pierwszej strefy w milimetrach, liczony od lewej (SPLIT_X) lub dolnej (SPLIT_Y) krawędzi
     * @param kerfMm grubość rzazu w milimetrach
     * @param depth  głębokość tego cięcia w drzewie, gdzie {@code 0} dzieli cały arkusz
     */
    public void split(CutAxis axis, int offset, int kerfMm, int depth) {
        requireFreeLeaf("dzielić");
        int span = axis == CutAxis.SPLIT_X ? width : height;
        if (offset <= 0 || offset + kerfMm > span) {
            throw new IllegalArgumentException(
                    "Linia cięcia musi mieścić się w strefie razem z rzazem, otrzymano offset=%d, kerf=%d, rozmiar=%d"
                            .formatted(offset, kerfMm, span));
        }
        int remainder = span - offset - kerfMm;
        if (axis == CutAxis.SPLIT_X) {
            this.cut = new CutSegment(CutAxis.SPLIT_X, x + offset, y, y + height, depth);
            this.first = new CutNode(x, y, offset, height);
            this.second = remainder > 0 ? new CutNode(x + offset + kerfMm, y, remainder, height) : null;
        } else {
            this.cut = new CutSegment(CutAxis.SPLIT_Y, y + offset, x, x + width, depth);
            this.first = new CutNode(x, y, width, offset);
            this.second = remainder > 0 ? new CutNode(x, y + offset + kerfMm, width, remainder) : null;
        }
    }

    /** Zajmuje wolny liść formatką; pozycja formatki musi odpowiadać lewemu dolnemu rogowi strefy. */
    public void occupy(PanelPlacement newPlacement) {
        requireFreeLeaf("zająć");
        if (newPlacement.x() != x || newPlacement.y() != y) {
            throw new IllegalArgumentException("Formatka musi startować w rogu strefy (%d, %d), otrzymano (%d, %d)"
                    .formatted(x, y, newPlacement.x(), newPlacement.y()));
        }
        if (!fits(newPlacement.width(), newPlacement.height())) {
            throw new IllegalArgumentException("Formatka %d x %d nie mieści się w strefie %d x %d"
                    .formatted(newPlacement.width(), newPlacement.height(), width, height));
        }
        this.placement = newPlacement;
    }

    public boolean isLeaf() {
        return cut == null;
    }

    /** Liść bez formatki — kandydat na kolejne ułożenie, a po zakończeniu rozkroju na zrzynkę albo odpad. */
    public boolean isFree() {
        return isLeaf() && placement == null;
    }

    public boolean fits(int panelWidth, int panelHeight) {
        return panelWidth <= width && panelHeight <= height;
    }

    /** Pole strefy; przy liściu zajętym obejmuje też ewentualny niewykorzystany naddatek wokół formatki. */
    public long area() {
        return (long) width * height;
    }

    /** Zbiera liście bez formatki, w stałej kolejności „najpierw pierwsza strefa” — determinizm packera. */
    public void collectFreeLeaves(List<CutNode> sink) {
        if (isLeaf()) {
            if (placement == null) {
                sink.add(this);
            }
            return;
        }
        first.collectFreeLeaves(sink);
        if (second != null) {
            second.collectFreeLeaves(sink);
        }
    }

    /** Zbiera wszystkie liście, także zajęte — potrzebne do bilansu pól arkusza. */
    public void collectLeaves(List<CutNode> sink) {
        if (isLeaf()) {
            sink.add(this);
            return;
        }
        first.collectLeaves(sink);
        if (second != null) {
            second.collectLeaves(sink);
        }
    }

    public void collectCuts(List<CutSegment> sink) {
        if (isLeaf()) {
            return;
        }
        sink.add(cut);
        first.collectCuts(sink);
        if (second != null) {
            second.collectCuts(sink);
        }
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public CutSegment cut() {
        return cut;
    }

    public CutNode first() {
        return first;
    }

    public CutNode second() {
        return second;
    }

    public PanelPlacement placement() {
        return placement;
    }

    private void requireFreeLeaf(String operation) {
        if (!isFree()) {
            throw new IllegalStateException("Można %s wyłącznie wolny liść drzewa cięć".formatted(operation));
        }
    }
}
