package pl.lucki.furniture_api.domain.board.merge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;

/**
 * Service responsible for merging duplicate boards by summing their quantities.
 */
@Slf4j
@Service
public class BoardMergeService {

    /**
     * Merges a list of boards, summing quantities for duplicates.
     *
     * @param boardList the list of boards to merge
     * @return a sorted set of merged boards
     */
    public Set<BoardDto> mergeToSet(List<BoardDto> boardList) {
        Objects.requireNonNull(boardList, "boardList cannot be null");
        return mergeDuplicates(boardList);
    }

    /**
     * Sums duplicates from new boards into existing set. Creates a new set with merged results.
     *
     * @param newBoards the new boards to add
     * @param existing  the existing boards
     * @return a new set with merged boards
     */
    public Set<BoardDto> sumDuplicates(Set<BoardDto> newBoards, Set<BoardDto> existing) {
        Objects.requireNonNull(newBoards, "newBoards cannot be null");
        Objects.requireNonNull(existing, "existing cannot be null");

        List<BoardDto> all = new ArrayList<>(existing.size() + newBoards.size());
        all.addAll(existing);
        all.addAll(newBoards);

        return mergeDuplicates(all);
    }

    /**
     * Merges new boards into an existing set, summing quantities for duplicates.
     *
     * @param newBoards the new boards to add
     * @param existing  the existing set to merge into (will be modified)
     * @return the modified existing set
     */
    public Set<BoardDto> mergeInto(Collection<BoardDto> newBoards, Set<BoardDto> existing) {
        Objects.requireNonNull(newBoards, "newBoards cannot be null");
        Objects.requireNonNull(existing, "existing cannot be null");

        List<BoardDto> all = new ArrayList<>(existing.size() + newBoards.size());
        all.addAll(existing);
        all.addAll(newBoards);

        Set<BoardDto> merged = mergeDuplicates(all);
        existing.clear();
        existing.addAll(merged);

        log.debug("Zsumowano duplikaty płyt, wynikowy rozmiar: {}", existing.size());
        return existing;
    }

    private Set<BoardDto> mergeDuplicates(Collection<BoardDto> boards) {
        Map<BoardDto, BoardDto> map = new HashMap<>();
        for (BoardDto b : boards) {
            BoardDto existing = map.get(b);
            if (existing == null) {
                map.put(b, b.copy());
            } else {
                existing.setQuantity(existing.getQuantity() + b.getQuantity());
            }
        }
        return new TreeSet<>(map.values());
    }
}
