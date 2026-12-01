package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

/**
 * Wspólne operacje na JSON-ie oparte na bibliotece Jackson (model {@link JsonNode}).
 * <p>
 * Parser jest skonfigurowany tak, aby nie zmieniać danych: liczby zmiennoprzecinkowe
 * są zachowywane dokładnie (np. {@code 1.10} pozostaje {@code 1.10}), a dodatkowe
 * znaki po zakończeniu dokumentu są traktowane jako błąd.
 */
final class JsonSupport {

    /** Współdzielony, bezpieczny wątkowo obiekt Jacksona do czytania i zapisu JSON-a. */
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true))
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    /**
     * Klasa narzędziowa, nie tworzy się jej obiektów.
     */
    private JsonSupport() {
    }

    /**
     * Parsuje tekst do drzewa {@link JsonNode}.
     *
     * @param json tekst JSON
     * @return korzeń drzewa
     * @throws InvalidJsonException gdy tekst jest pusty lub niepoprawny
     */
    static JsonNode parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new InvalidJsonException("Niepoprawny JSON: wejście jest puste", null);
        }
        try {
            JsonNode node = MAPPER.readTree(json);
            if (node == null || node.isMissingNode()) {
                throw new InvalidJsonException("Niepoprawny JSON: brak danych", null);
            }
            return node;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Niepoprawny JSON: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * Zapisuje drzewo w jednej linii, bez zbędnych odstępów.
     *
     * @param node drzewo JSON
     * @return zminifikowany tekst
     */
    static String writeCompact(JsonNode node) {
        try {
            return MAPPER.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Nie udało się zapisać JSON-a", e);
        }
    }

    /**
     * Zapisuje drzewo z wcięciami i znakami nowej linii.
     *
     * @param node drzewo JSON
     * @return sformatowany tekst
     */
    static String writePretty(JsonNode node) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Nie udało się zapisać JSON-a", e);
        }
    }
}