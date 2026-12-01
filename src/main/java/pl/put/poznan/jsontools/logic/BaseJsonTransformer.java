package pl.put.poznan.jsontools.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Podstawowa transformacja (rola "Konkretny komponent" we wzorcu Dekorator).
 * <p>
 * Sprawdza, czy wejście jest poprawnym JSON-em, i zwraca je bez zmian.
 * Jest zawsze najgłębszym elementem łańcucha dekoratorów, dzięki czemu
 * każda operacja zgłasza błąd dla niepoprawnego JSON-a.
 */
public class BaseJsonTransformer implements JsonTransformer {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(BaseJsonTransformer.class);

    /**
     * Waliduje wejście i zwraca je bez zmian.
     *
     * @param json wejściowy tekst JSON
     * @return ten sam tekst
     * @throws InvalidJsonException gdy wejście nie jest poprawnym JSON-em
     */
    @Override
    public String transform(String json) {
        logger.debug("Walidacja wejścia ({} znaków)", json == null ? 0 : json.length());
        JsonSupport.parse(json);
        return json;
    }
}