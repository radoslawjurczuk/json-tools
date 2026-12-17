package pl.put.poznan.jsontools.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.logic.JsonTransformerBuilder;
import pl.put.poznan.jsontools.logic.LineDifference;
import pl.put.poznan.jsontools.logic.TextComparator;

import java.util.List;
import java.util.Locale;

/**
 * Kontroler REST udostępniający funkcje JSON tools.
 * <p>
 * Kontroler nie zawiera logiki przetwarzania JSON-a. Tylko przekazuje dane do
 * {@link JsonTransformerBuilder} i {@link TextComparator} z pakietu {@code logic}. Błędy
 * (np. niepoprawny JSON) są zamieniane na odpowiedzi HTTP 400 przez
 * {@link RestExceptionHandler}.
 * <p>
 * Endpointy (wszystkie {@code POST}, odpowiedź w formacie JSON):
 * <ul>
 *   <li>{@code /api/minify} - ciało: JSON, wynik: JSON w jednej linii</li>
 *   <li>{@code /api/pretty} - ciało: JSON, wynik: JSON z wcięciami</li>
 *   <li>{@code /api/include?properties=a,b} - zostawia tylko podane własności</li>
 *   <li>{@code /api/exclude?properties=a,b} - usuwa podane własności</li>
 *   <li>{@code /api/sort} - sortuje klucze alfabetycznie na każdym poziomie zagnieżdżenia</li>
 *   <li>{@code /api/transform} - dowolna kombinacja operacji (patrz {@link TransformRequest})</li>
 *   <li>{@code /api/compare} - porównanie dwóch tekstów linia po linii (patrz {@link CompareRequest})</li>
 * </ul>
 */
@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class JsonToolsController {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

    /** Porównywarka tekstów używana przez endpoint {@code /api/compare}. */
    private final TextComparator comparator = new TextComparator();

    /**
     * Minifikuje JSON.
     *
     * @param json tekst JSON w ciele żądania
     * @return JSON w jednej linii
     */
    @PostMapping("/minify")
    public String minify(@RequestBody String json) {
        logger.info("POST /api/minify");
        return new JsonTransformerBuilder().minify().build().transform(json);
    }

    /**
     * Formatuje JSON z wcięciami.
     *
     * @param json tekst JSON w ciele żądania
     * @return sformatowany JSON
     */
    @PostMapping("/pretty")
    public String pretty(@RequestBody String json) {
        logger.info("POST /api/pretty");
        return new JsonTransformerBuilder().prettyPrint().build().transform(json);
    }

    /**
     * Zostawia w JSON-ie tylko podane własności.
     *
     * @param json       tekst JSON w ciele żądania
     * @param properties nazwy własności do zachowania (po przecinku)
     * @return zminifikowany JSON z wybranymi własnościami
     */
    @PostMapping("/include")
    public String include(@RequestBody String json, @RequestParam List<String> properties) {
        logger.info("POST /api/include, własności: {}", properties);
        return new JsonTransformerBuilder().include(properties).build().transform(json);
    }

    /**
     * Usuwa z JSON-a podane własności.
     *
     * @param json       tekst JSON w ciele żądania
     * @param properties nazwy własności do usunięcia (po przecinku)
     * @return zminifikowany JSON bez wskazanych własności
     */
    @PostMapping("/exclude")
    public String exclude(@RequestBody String json, @RequestParam List<String> properties) {
        logger.info("POST /api/exclude, własności: {}", properties);
        return new JsonTransformerBuilder().exclude(properties).build().transform(json);
    }

    /**
     * Sortuje klucze JSON-a alfabetycznie na każdym poziomie zagnieżdżenia.
     *
     * @param json tekst JSON w ciele żądania
     * @return zminifikowany JSON z posortowanymi kluczami
     */
    @PostMapping("/sort")
    public String sort(@RequestBody String json) {
        logger.info("POST /api/sort");
        return new JsonTransformerBuilder().sortKeys().build().transform(json);
    }

    /**
     * Wykonuje dowolną kombinację operacji w podanej kolejności.
     *
     * @param request JSON do przetworzenia i lista operacji
     * @return wynik przetwarzania
     * @throws IllegalArgumentException dla nieznanej operacji lub braku własności
     */
    @PostMapping("/transform")
    public String transform(@RequestBody TransformRequest request) {
        List<TransformRequest.Operation> operations = request.getOperations();
        logger.info("POST /api/transform, liczba operacji: {}",
                operations == null ? 0 : operations.size());

        JsonTransformerBuilder builder = new JsonTransformerBuilder();
        if (operations != null) {
            for (TransformRequest.Operation op : operations) {
                apply(builder, op);
            }
        }
        return builder.build().transform(request.getJson());
    }

    /**
     * Porównuje dwa teksty linia po linii.
     *
     * @param request pierwszy i drugi tekst do porównania
     * @return lista linii, które się różnią (pusta, gdy teksty są takie same)
     */
    @PostMapping("/compare")
    public List<LineDifference> compare(@RequestBody CompareRequest request) {
        logger.info("POST /api/compare");
        return comparator.compare(request.getFirst(), request.getSecond());
    }

    /**
     * Dodaje do budowniczego krok odpowiadający operacji z żądania.
     */
    private void apply(JsonTransformerBuilder builder, TransformRequest.Operation op) {
        String type = op.getType() == null ? "" : op.getType().toLowerCase(Locale.ROOT);
        List<String> props = op.getProperties();
        switch (type) {
            case "minify":
                builder.minify();
                break;
            case "pretty":
                builder.prettyPrint();
                break;
            case "include":
                builder.include(requireProperties(type, props));
                break;
            case "exclude":
                builder.exclude(requireProperties(type, props));
                break;
            case "sort":
                builder.sortKeys();
                break;
            default:
                throw new IllegalArgumentException("Nieznana operacja: '" + op.getType()
                        + "' (dozwolone: minify, pretty, include, exclude, sort)");
        }
    }

    /**
     * Sprawdza, czy operacja filtrująca dostała niepustą listę własności.
     */
    private List<String> requireProperties(String type, List<String> props) {
        if (props == null || props.isEmpty()) {
            throw new IllegalArgumentException("Operacja '" + type + "' wymaga listy własności");
        }
        return props;
    }
}