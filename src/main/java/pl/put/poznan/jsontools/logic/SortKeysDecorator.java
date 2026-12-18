package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dekorator sortujący klucze obiektów JSON alfabetycznie (rola "Konkretny dekorator" we wzorcu Dekorator).
 * <p>
 * Sortuje klucze na każdym poziomie zagnieżdżenia, także w obiektach umieszczonych w tablicach.
 * Kolejność elementów tablic i wszystkie wartości nie ulegają zmianie, więc kształt danych
 * pozostaje taki sam. Wynik jest zapisywany w postaci zminifikowanej; aby go sformatować,
 * należy dodatkowo użyć {@link PrettyPrintDecorator}.
 */
public class SortKeysDecorator extends JsonTransformerDecorator {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(SortKeysDecorator.class);

    /**
     * Tworzy dekorator sortujący klucze w wyniku podanej transformacji.
     *
     * @param wrapped transformacja wykonywana przed sortowaniem
     */
    public SortKeysDecorator(JsonTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Sortuje klucze w całym dokumencie.
     *
     * @param json poprawny tekst JSON
     * @return zminifikowany JSON z kluczami posortowanymi alfabetycznie
     */
    @Override
    protected String decorate(String json) {
        String result = JsonSupport.writeCompact(sort(JsonSupport.parse(json)));
        logger.debug("Sortowanie kluczy: {} znaków", result.length());
        return result;
    }

    /**
     * Rekurencyjnie tworzy kopię węzła z kluczami obiektów ułożonymi alfabetycznie.
     *
     * @param node przetwarzany węzeł drzewa
     * @return obiekt z posortowanymi kluczami, tablica z przetworzonymi elementami
     *         albo ten sam węzeł, jeśli jest wartością prostą
     */
    private JsonNode sort(JsonNode node) {
        if (node.isObject()) {
            List<String> names = new ArrayList<>();
            node.fieldNames().forEachRemaining(names::add);
            Collections.sort(names);
            ObjectNode sorted = JsonNodeFactory.instance.objectNode();
            for (String name : names) {
                sorted.set(name, sort(node.get(name)));
            }
            return sorted;
        }
        if (node.isArray()) {
            ArrayNode array = JsonNodeFactory.instance.arrayNode();
            for (JsonNode element : node) {
                array.add(sort(element));
            }
            return array;
        }
        return node;
    }
}