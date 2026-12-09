package pl.put.poznan.jsontools.logic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextComparatorTest {

    private final TextComparator comparator = new TextComparator();

    @Test
    void identicalTextsHaveNoDifferences() {
        assertTrue(comparator.compare("a\nb", "a\nb").isEmpty());
    }

    @Test
    void reportsChangedLine() {
        List<LineDifference> diff = comparator.compare("a\nb\nc", "a\nX\nc");

        assertEquals(1, diff.size());
        assertEquals(2, diff.get(0).getLineNumber());
        assertEquals("b", diff.get(0).getLeft());
        assertEquals("X", diff.get(0).getRight());
    }

    @Test
    void bothEmptyHaveNoDifferences() {
        assertTrue(comparator.compare("", "").isEmpty());
        assertTrue(comparator.compare(null, "").isEmpty());
    }

    @Test
    void oneEmptyMarksWholeTextAsDifference() {
        List<LineDifference> diff = comparator.compare("", "a\nb");

        assertEquals(2, diff.size());
        assertEquals(1, diff.get(0).getLineNumber());
        assertNull(diff.get(0).getLeft());
        assertEquals("a", diff.get(0).getRight());
        assertEquals("b", diff.get(1).getRight());
    }

    @Test
    void differentLengthsReportExtraLines() {
        List<LineDifference> diff = comparator.compare("a\nb\nc", "a");

        assertEquals(2, diff.size());
        assertEquals(2, diff.get(0).getLineNumber());
        assertEquals("b", diff.get(0).getLeft());
        assertNull(diff.get(0).getRight());
        assertEquals(3, diff.get(1).getLineNumber());
    }

    @Test
    void handlesWindowsLineEndings() {
        assertTrue(comparator.compare("a\r\nb", "a\nb").isEmpty());
    }
}
