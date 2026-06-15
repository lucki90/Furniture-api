package pl.lucki.furniture_api.domain.board.veneer;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Represents the complete set of edges on a single board that are veneered.
 *
 * <p>Instances are immutable. Use the factory methods {@link #of(VeneerEdge...)},
 * {@link #empty()}, or {@link #allEdges()} to create them.</p>
 */
public record VeneerEdges(Set<VeneerEdge> edges) {

    /**
     * Empty (no edges veneered).
     */
    public static final VeneerEdges NONE = new VeneerEdges(Collections.emptySet());

    /**
     * All four edges veneered.
     */
    public static final VeneerEdges ALL = new VeneerEdges(EnumSet.allOf(VeneerEdge.class));

    /**
     * Compact record canonical constructor - wraps the set in an unmodifiable view.
     */
    public VeneerEdges {
        edges = Collections.unmodifiableSet(edges);
    }

    /**
     * Creates a VeneerEdges with no edges veneered.
     */
    public static VeneerEdges empty() {
        return NONE;
    }

    /**
     * Creates a VeneerEdges with all four edges veneered.
     */
    public static VeneerEdges allEdges() {
        return ALL;
    }

    /**
     * Creates a VeneerEdges for the given edges.
     *
     * @param edges one or more edges; duplicates are silently ignored
     */
    public static VeneerEdges of(VeneerEdge... edges) {
        if (edges == null || edges.length == 0) {
            return NONE;
        }
        EnumSet<VeneerEdge> set = EnumSet.copyOf(Arrays.asList(edges));
        return new VeneerEdges(Collections.unmodifiableSet(set));
    }

    /**
     * Returns the total number of veneered edges (0-4).
     */
    public int totalEdgeCount() {
        return edges.size();
    }

    /**
     * Returns true when no edges are veneered.
     */
    public boolean isEmpty() {
        return edges.isEmpty();
    }

    /**
     * Returns a comma-separated Polish label, e.g. {@code "przód, góra, dół"}. Returns an empty string when there are
     * no veneered edges.
     */
    public String toPolishLabel() {
        return toLabel("PL");
    }

    /**
     * Returns a comma-separated localized label.
     */
    public String toLabel(String lang) {
        if (edges.isEmpty()) {
            return "";
        }
        return edges.stream()
                .map(edge -> edge.toLabel(lang))
                .collect(Collectors.joining(", "));
    }
}
