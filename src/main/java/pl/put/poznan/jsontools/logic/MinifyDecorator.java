package pl.put.poznan.jsontools.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dekorator minifikujący JSON (rola "Konkretny dekorator" we wzorcu Dekorator).
 * <p>
 * Usuwa wszystkie zbędne odstępy i znaki nowej linii, tak aby cały zapis
 * mieścił się w jednej linii. Kształt danych nie ulega zmianie.
 */
public class MinifyDecorator extends JsonTransformerDecorator {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(MinifyDecorator.class);

    /**
     * Tworzy dekorator minifikujący wynik podanej transformacji.
     *
     * @param wrapped transformacja wykonywana przed minifikacją
     */
    public MinifyDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Zapisuje JSON w postaci zminifikowanej.
     *
     * @param json poprawny tekst JSON
     * @return JSON w jednej linii, bez zbędnych spacji
     */
    @Override
    protected String decorate(String json) {
        String result = JsonSupport.writeCompact(JsonSupport.parse(json));
        logger.debug("Minifikacja: {} -> {} znaków", json.length(), result.length());
        return result;
    }
}