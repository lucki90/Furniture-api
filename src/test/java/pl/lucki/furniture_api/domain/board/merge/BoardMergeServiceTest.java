package pl.lucki.furniture_api.domain.board.merge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

/**
 * Unit tests for BoardMergeService — mergowanie i sumowanie duplikatów płyt.
 */
@DisplayName("BoardMergeService")
class BoardMergeServiceTest {

    private BoardMergeService service;

    @BeforeEach
    void setUp() {
        service = new BoardMergeService();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private BoardDto board(String material, int sideX, int sideY, int qty) {
        return BoardDto.builder()
                .material(material)
                .boardThickness(18)
                .color("WHITE")
                .sideX(sideX)
                .sideY(sideY)
                .quantity(qty)
                .build();
    }

    private BoardDto lShapeBoard(int sideX, int sideY, int cutoutA, int cutoutB, int qty) {
        return BoardDto.builder()
                .material("CHIPBOARD")
                .boardThickness(18)
                .color("WHITE")
                .boardName("SHELF_L_SHAPE")
                .sideX(sideX)
                .sideY(sideY)
                .lShapeCutoutLengthAMm(cutoutA)
                .lShapeCutoutLengthBMm(cutoutB)
                .quantity(qty)
                .build();
    }

    private PriceEntryDto priceEntry(String name) {
        return PriceEntryDto.builder()
                .id(1L)
                .name(name)
                .build();
    }

    // ── mergeToSet ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("mergeToSet()")
    class MergeToSetTests {

        @Test
        @DisplayName("Pusta lista — zwraca pusty TreeSet")
        void emptyList_returnsEmptySet() {
            Set<BoardDto> result = service.mergeToSet(new ArrayList<>());
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Jedna płyta — zwraca set z jedną płytą")
        void singleBoard_returnsSingletonSet() {
            BoardDto b = board("CHIPBOARD", 500, 700, 2);
            Set<BoardDto> result = service.mergeToSet(List.of(b));
            assertThat(result).hasSize(1);
            assertThat(result.iterator().next().getQuantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("Dwie różne płyty — zwraca 2 elementy")
        void twoDifferentBoards_returnsTwoElements() {
            BoardDto b1 = board("CHIPBOARD", 500, 700, 1);
            BoardDto b2 = board("CHIPBOARD", 400, 600, 1);
            Set<BoardDto> result = service.mergeToSet(List.of(b1, b2));
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Dwa duplikaty — sumuje ilości")
        void twoIdenticalBoards_sumQuantities() {
            BoardDto b1 = board("CHIPBOARD", 500, 700, 3);
            BoardDto b2 = board("CHIPBOARD", 500, 700, 2);
            Set<BoardDto> result = service.mergeToSet(List.of(b1, b2));
            assertThat(result).hasSize(1);
            assertThat(result.iterator().next().getQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("L-shape boards with the same outer size but different CNC cutout must not merge")
        void lShapeBoardsWithDifferentCutouts_shouldStaySeparate() {
            BoardDto lowerCornerShelf = lShapeBoard(842, 712, 350, 202, 1);
            BoardDto upperCornerShelf = lShapeBoard(842, 712, 540, 392, 1);

            Set<BoardDto> result = service.mergeToSet(List.of(lowerCornerShelf, upperCornerShelf));

            assertThat(result).hasSize(2);
            assertThat(result)
                    .extracting(BoardDto::getLShapeCutoutLengthAMm, BoardDto::getLShapeCutoutLengthBMm)
                    .containsExactlyInAnyOrder(
                            org.assertj.core.groups.Tuple.tuple(350, 202),
                            org.assertj.core.groups.Tuple.tuple(540, 392));
        }

        @Test
        @DisplayName("Plyty rozniace sie tylko metadanymi pricingu nadal sa traktowane jako duplikaty")
        void boardsDifferingOnlyByPricingMetadata_shouldStillMerge() {
            BoardDto first = board("CHIPBOARD", 500, 700, 3);
            first.setTranslationKey("board.first");
            first.setPriceEntry(priceEntry("Price A"));

            BoardDto second = board("CHIPBOARD", 500, 700, 2);
            second.setTranslationKey("board.second");
            second.setPriceEntry(priceEntry("Price B"));

            Set<BoardDto> result = service.mergeToSet(List.of(first, second));

            assertThat(result)
                    .singleElement()
                    .extracting(BoardDto::getQuantity, BoardDto::getTranslationKey,
                            board -> board.getPriceEntry().getName())
                    .containsExactly(5, "board.first", "Price A");
        }

        @Test
        @DisplayName("Trzy płyty — dwie identyczne + jedna unikalna — poprawnie scala")
        void threeBoardsTwoDuplicates_correctMerge() {
            BoardDto dup1 = board("MDF", 300, 400, 1);
            BoardDto dup2 = board("MDF", 300, 400, 4);
            BoardDto unique = board("MDF", 300, 500, 2);
            Set<BoardDto> result = service.mergeToSet(List.of(dup1, dup2, unique));
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("null lista — NullPointerException")
        void nullList_throwsNullPointerException() {
            assertThatNullPointerException()
                    .isThrownBy(() -> service.mergeToSet(null));
        }
    }

    // ── sumDuplicates ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("sumDuplicates()")
    class SumDuplicatesTests {

        @Test
        @DisplayName("Nowe + istniejące bez duplikatów — zwraca sumę obu")
        void noOverlap_returnsCombined() {
            Set<BoardDto> existing = new TreeSet<>(List.of(board("MDF", 100, 200, 1)));
            Set<BoardDto> newBoards = new TreeSet<>(List.of(board("MDF", 300, 400, 2)));
            Set<BoardDto> result = service.sumDuplicates(newBoards, existing);
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Duplikat — sumuje ilości w nowym secie")
        void withDuplicate_sumsQuantity() {
            BoardDto b = board("CHIPBOARD", 500, 700, 3);
            Set<BoardDto> existing = new TreeSet<>(List.of(b));
            Set<BoardDto> newBoards = new TreeSet<>(List.of(board("CHIPBOARD", 500, 700, 7)));
            Set<BoardDto> result = service.sumDuplicates(newBoards, existing);
            assertThat(result).hasSize(1);
            assertThat(result.iterator().next().getQuantity()).isEqualTo(10);
        }

        @Test
        @DisplayName("Oba puste — zwraca pusty set")
        void bothEmpty_returnsEmpty() {
            Set<BoardDto> result = service.sumDuplicates(new TreeSet<>(), new TreeSet<>());
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("null newBoards — NullPointerException")
        void nullNewBoards_throwsNpe() {
            assertThatNullPointerException()
                    .isThrownBy(() -> service.sumDuplicates(null, new TreeSet<>()));
        }

        @Test
        @DisplayName("null existing — NullPointerException")
        void nullExisting_throwsNpe() {
            assertThatNullPointerException()
                    .isThrownBy(() -> service.sumDuplicates(new TreeSet<>(), null));
        }
    }

    // ── mergeInto ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("mergeInto()")
    class MergeIntoTests {

        @Test
        @DisplayName("Duplikat — modyfikuje istniejący set in-place")
        void duplicate_modifiesExistingSetInPlace() {
            Set<BoardDto> existing = new TreeSet<>();
            existing.add(board("CHIPBOARD", 500, 700, 2));

            service.mergeInto(List.of(board("CHIPBOARD", 500, 700, 3)), existing);

            assertThat(existing).hasSize(1);
            assertThat(existing.iterator().next().getQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("Bez duplikatów — dodaje nowe elementy do istniejącego setu")
        void noDuplicate_addsNewToExisting() {
            Set<BoardDto> existing = new TreeSet<>();
            existing.add(board("CHIPBOARD", 500, 700, 1));

            service.mergeInto(List.of(board("MDF", 300, 400, 1)), existing);

            assertThat(existing).hasSize(2);
        }

        @Test
        @DisplayName("Pusta kolekcja nowych — istniejący set bez zmian")
        void emptyNew_existingUnchanged() {
            Set<BoardDto> existing = new TreeSet<>();
            existing.add(board("CHIPBOARD", 500, 700, 4));

            service.mergeInto(List.of(), existing);

            assertThat(existing).hasSize(1);
            assertThat(existing.iterator().next().getQuantity()).isEqualTo(4);
        }

        @Test
        @DisplayName("null newBoards — NullPointerException")
        void nullNewBoards_throwsNpe() {
            assertThatNullPointerException()
                    .isThrownBy(() -> service.mergeInto(null, new TreeSet<>()));
        }
    }
}
