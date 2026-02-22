package pl.lucki.furniture_api.infrastructure.util;

import java.util.Comparator;
import java.util.List;

public class StringListComparator implements Comparator<List<String>> {

    private static final Comparator<String> STRING_COMPARATOR =
            Comparator.nullsFirst(Comparator.naturalOrder());

    @Override
    public int compare(List<String> a, List<String> b) {
        return compareStringList(a, b);
    }

    public static int compareStringList(List<String> strings1, List<String> strings2) {
        if (strings1 == null && strings2 == null) {
            return 0;
        }
        if (strings1 == null) {
            return -1;
        }
        if (strings2 == null) {
            return 1;
        }

        int minSize = Math.min(strings1.size(), strings2.size());
        for (int i = 0; i < minSize; i++) {
            int elCmp = StringListComparator.STRING_COMPARATOR.compare(strings1.get(i), strings2.get(i));
            if (elCmp != 0) {
                return elCmp;
            }
        }
        return Integer.compare(strings1.size(), strings2.size());
    }
}