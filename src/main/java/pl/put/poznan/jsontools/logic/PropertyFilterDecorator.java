package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Dekorator filtrujący własności obiektów JSON
 * <p>
 * Rekurencyjnie przechodzi po całym drzewie JSON (obiekty i tablice) i usuwa te
 * własności, dla których {@link #keep(String)} zwraca {@code false}.
 * Konkretne dekoratory decydują, które własności zostają.
 * Wynik jest zapisywany w postaci zminifikowanej.
 */
public abstract class PropertyFilterDecorator extends JsonTransformerDecorator {

    private static final Logger logger = LoggerFactory.getLogger(PropertyFilterDecorator.class);

    /** Nazwy własności, według których odbywa się filtrowanie. */
    protected final Set<String> properties;

    /**
     * Tworzy dekorator filtrujący wynik podanej transformacji.
     * @param wrapped    transformacja wykonywana przed filtrowaniem
     * @param properties nazwy własności użyte do filtrowania
     */
    protected PropertyFilterDecorator(JsonTransformer wrapped, Set<String> properties) {
        super(wrapped);
        this.properties = Set.copyOf(Objects.requireNonNull(properties, "properties"));
    }

    /**
     * Decyduje czy własność ma pozostać w wyniku.
     * @param name nazwa własności obiektu JSON
     * @return {@code true}, jeśli własność ma zostać zachowana
     */
    protected abstract boolean keep(String name);

    /**
     * Usuwa niechciane własności z całego dokumentu.
     * @param json poprawny tekst JSON
     * @return zminifikowany JSON bez odfiltrowanych własności
     */
    @Override
    protected String decorate(String json) {
        JsonNode root = JsonSupport.parse(json);
        filter(root);
        String result = JsonSupport.writeCompact(root);
        logger.debug("Filtrowanie po {} własnościach: {} -> {} znaków",
                properties.size(), json.length(), result.length());
        return result;
    }

    /**
     * Rekurencyjnie filtruje węzeł dla obiektu usuwa niechciane własności.
     * @param node przetwarzany węzeł drzewa (modyfikowany w miejscu)
     */
    private void filter(JsonNode node) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> it = node.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> entry = it.next();
                if (keep(entry.getKey())) {
                    filter(entry.getValue());
                } else {
                    it.remove();
                }
            }
        } else if (node.isArray()) {
            node.forEach(this::filter);
        }
    }
}
