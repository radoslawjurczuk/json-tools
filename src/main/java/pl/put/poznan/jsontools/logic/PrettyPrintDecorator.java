package pl.put.poznan.jsontools.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dekorator formatujący JSON (rola "Konkretny dekorator" we wzorcu Dekorator).
 * <p>
 * Zamienia zapis na pełną, czytelną postać: dodaje wcięcia i znaki nowej linii.
 * Kształt danych nie ulega zmianie.
 */
public class PrettyPrintDecorator extends JsonTransformerDecorator {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(PrettyPrintDecorator.class);

    /**
     * Tworzy dekorator formatujący wynik podanej transformacji.
     *
     * @param wrapped transformacja wykonywana przed formatowaniem
     */
    public PrettyPrintDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Zapisuje JSON z wcięciami.
     *
     * @param json poprawny tekst JSON
     * @return sformatowany JSON
     */
    @Override
    protected String decorate(String json) {
        String result = JsonSupport.writePretty(JsonSupport.parse(json));
        logger.debug("Formatowanie: {} -> {} znaków", json.length(), result.length());
        return result;
    }
}