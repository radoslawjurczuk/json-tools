package pl.put.poznan.jsontools.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Porównuje dwa teksty linia po linii i zwraca linie, w których występuja różnice.
 */
public class TextComparator {

    private static final Logger logger = LoggerFactory.getLogger(TextComparator.class);

    /**
     * Porównuje dwa teksty.
     * @param first  pierwszy tekst)
     * @param second drugi tekst)
     * @return lista różnic w kolejności numerów linii - pusta, gdy teksty są takie same
     */
    public List<LineDifference> compare(String first, String second) {
        List<String> a = lines(first);
        List<String> b = lines(second);
        List<LineDifference> result = new ArrayList<>();

        int max = Math.max(a.size(), b.size());
        for (int i = 0; i < max; i++) {
            String left = i < a.size() ? a.get(i) : null;
            String right = i < b.size() ? b.get(i) : null;
            if (left == null || right == null || !left.equals(right)) {
                result.add(new LineDifference(i + 1, left, right));
            }
        }
        logger.debug("Porównanie: {} i {} linii, {} różnic", a.size(), b.size(), result.size());
        return result;
    }

    /** Dzieli tekst na linie. Pusty tekst to zero linii. */
    private List<String> lines(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        return List.of(text.split("\\R", -1));
    }
}
