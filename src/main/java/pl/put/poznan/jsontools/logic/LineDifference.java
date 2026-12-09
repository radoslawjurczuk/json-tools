package pl.put.poznan.jsontools.logic;
/**
 * Opis różnicy między tekstami: numer linii i jej treść w obu tekstach.
 */
public class LineDifference {

    /** Numer linii liczony od 1. */
    private final int lineNumber;
    /** Treść linii w pierwszym tekście*/
    private final String left;
    /** Treść linii w drugim tekście*/
    private final String right;

    /**
     * @param lineNumber numer linii od 1
     * @param leftlinia z pierwszego tekstu
     * @param right linia z drugiego tekstu
     */
    public LineDifference(int lineNumber, String left, String right) {
        this.lineNumber = lineNumber;
        this.left = left;
        this.right = right;
    }

    /** @return numer linii */
    public int getLineNumber() { return lineNumber; }

    /** @return linia z pierwszego tekstu*/
    public String getLeft() { return left; }

    /** @return linia z drugiego tekstu*/
    public String getRight() { return right; }
}
