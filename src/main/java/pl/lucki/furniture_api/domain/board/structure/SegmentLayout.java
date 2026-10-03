package pl.lucki.furniture_api.domain.board.structure;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;

/**
 * Geometria szafki segmentowej (słupka) w pionie — jedno źródło świateł segmentów i pleców.
 *
 * <p>Wysokość segmentu to jego część zewnętrznej wysokości szafki (suma wysokości = wysokość korpusu). Od góry: wieniec
 * górny {@code [0, T]}; segment {@code k} zaczyna się w {@code start_k} (suma poprzednich wysokości) i ma własną dolną
 * płytę — przegrodę albo wieniec dolny {@code [end_k − T, end_k]}. Pierwszy segment ma też wieniec górny. Światło
 * segmentu: {@code wysokość − T − (k == 0 ? T : 0)}; suma świateł = {@code H − (n + 1)·T}.</p>
 *
 * <p>Plecy: każda ciągła grupa segmentów bez wnęki AGD ({@link #BACKLESS_SEGMENTS}) ma własne plecy przybite do płyt
 * nad i pod grupą — od góry płyty nad pierwszym segmentem grupy do dołu dolnej płyty ostatniego. Bez wnęk AGD jest
 * jedna grupa na całą wysokość.</p>
 *
 * @param boardThicknessMm grubość płyty korpusu (wieńce, przegrody)
 * @param slots            segmenty od góry
 */
public record SegmentLayout(int boardThicknessMm, List<SegmentSlot> slots) {

    /** Wnęki na sprzęt bez pleców (wentylacja, przyłącza) — jak wnęka piekarnika w szafce dolnej. */
    static final Set<SegmentTypeEnum> BACKLESS_SEGMENTS =
            EnumSet.of(SegmentTypeEnum.OVEN, SegmentTypeEnum.MICROWAVE, SegmentTypeEnum.DISHWASHER);

    public SegmentLayout {
        slots = List.copyOf(slots);
    }

    /**
     * Układ segmentów posortowanych po {@code orderIndex} (0 = najwyżej). Brak segmentów daje pusty układ.
     */
    public static SegmentLayout of(List<SegmentRequest> segments, int boardThicknessMm) {
        if (segments == null || segments.isEmpty()) {
            return new SegmentLayout(boardThicknessMm, List.of());
        }
        List<SegmentRequest> sorted = segments.stream()
                .sorted(Comparator.comparingInt(SegmentRequest::getOrderIndex))
                .toList();
        List<SegmentSlot> slots = new ArrayList<>(sorted.size());
        int start = 0;
        for (int index = 0; index < sorted.size(); index++) {
            SegmentRequest segment = sorted.get(index);
            int height = segment.getHeight();
            slots.add(new SegmentSlot(index, segment.getSegmentType(), start, height,
                    start + (index == 0 ? boardThicknessMm : 0),
                    openingHeightMm(height, index, boardThicknessMm)));
            start += height;
        }
        return new SegmentLayout(boardThicknessMm, slots);
    }

    /**
     * Światło segmentu: wysokość minus jego dolna płyta i — dla pierwszego segmentu — wieniec górny.
     */
    public static int openingHeightMm(int segmentHeightMm, int segmentIndex, int boardThicknessMm) {
        return segmentHeightMm - boardThicknessMm - (segmentIndex == 0 ? boardThicknessMm : 0);
    }

    /**
     * Plecy dla ciągłych grup segmentów bez wnęki AGD, od góry.
     */
    public List<BackPanelSpan> backPanelSpans() {
        List<BackPanelSpan> spans = new ArrayList<>();
        Integer first = null;
        for (SegmentSlot slot : slots) {
            if (slot.backless()) {
                addSpan(spans, first, slot.index() - 1);
                first = null;
            } else if (first == null) {
                first = slot.index();
            }
        }
        addSpan(spans, first, slots.size() - 1);
        return List.copyOf(spans);
    }

    private void addSpan(List<BackPanelSpan> spans, Integer first, int last) {
        if (first == null || last < first) {
            return;
        }
        SegmentSlot top = slots.get(first);
        int topMm = first == 0 ? 0 : top.startMm() - boardThicknessMm;
        spans.add(new BackPanelSpan(first, last, topMm, slots.get(last).endMm()));
    }

    /**
     * Segment w pionie.
     *
     * @param index           kolejność od góry (0 = najwyżej)
     * @param type            typ segmentu
     * @param startMm         górna krawędź segmentu od góry szafki
     * @param heightMm        wysokość segmentu (część wysokości szafki)
     * @param openingTopMm    górna krawędź światła
     * @param openingHeightMm światło (wysokość wnęki między płytami)
     */
    public record SegmentSlot(int index, SegmentTypeEnum type, int startMm, int heightMm, int openingTopMm,
                              int openingHeightMm) {

        public int endMm() {
            return startMm + heightMm;
        }

        /** Wnęka AGD bez pleców. */
        public boolean backless() {
            return type != null && BACKLESS_SEGMENTS.contains(type);
        }
    }

    /**
     * Plecy grupy segmentów {@code firstIndex..lastIndex}: od {@code topMm} do {@code bottomMm} (od góry szafki).
     */
    public record BackPanelSpan(int firstIndex, int lastIndex, int topMm, int bottomMm) {

        public int heightMm() {
            return bottomMm - topMm;
        }
    }
}
