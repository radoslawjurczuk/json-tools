package pl.put.poznan.jsontools.logic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Budowniczy łańcucha dekoratorów (wzorzec Budowniczy).
 * <p>
 * Pozwala złożyć transformację z wybranych operacji bez ręcznego zagnieżdżania
 * konstruktorów dekoratorów. Operacje są wykonywane w kolejności wywołań metod,
 * a najgłębszym elementem łańcucha jest zawsze {@link BaseJsonTransformer},
 * więc każda zbudowana transformacja zgłasza błąd dla niepoprawnego JSON-a.
 * <p>
 * Przykład:
 * <pre>{@code
 * JsonTransformer t = new JsonTransformerBuilder()
 *         .exclude("password", "token")
 *         .prettyPrint()
 *         .build();
 * String wynik = t.transform(json);
 * }</pre>
 * Odpowiada to ręcznemu zapisowi:
 * {@code new PrettyPrintDecorator(new ExcludePropertiesDecorator(new BaseJsonTransformer(), ...))}.
 */
public class JsonTransformerBuilder {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(JsonTransformerBuilder.class);

    /** Kolejne kroki łańcucha, w kolejności wykonywania. */
    private final List<Step> steps = new ArrayList<>();

    /**
     * Jeden krok łańcucha: opakowuje dotychczasową transformację w dekorator.
     */
    @FunctionalInterface
    private interface Step {
        /**
         * @param inner dotychczasowa transformacja
         * @return transformacja z dodanym dekoratorem
         */
        JsonTransformer wrap(JsonTransformer inner);
    }

    /**
     * Dodaje minifikację ({@link MinifyDecorator}).
     *
     * @return ten budowniczy
     */
    public JsonTransformerBuilder minify() {
        steps.add(MinifyDecorator::new);
        return this;
    }

    /**
     * Dodaje formatowanie z wcięciami ({@link PrettyPrintDecorator}).
     *
     * @return ten budowniczy
     */
    public JsonTransformerBuilder prettyPrint() {
        steps.add(PrettyPrintDecorator::new);
        return this;
    }

    /**
     * Dodaje sortowanie kluczy alfabetycznie ({@link SortKeysDecorator}).
     *
     * @return ten budowniczy
     */
    public JsonTransformerBuilder sortKeys() {
        steps.add(SortKeysDecorator::new);
        return this;
    }

    /**
     * Dodaje pozostawienie tylko podanych własności ({@link IncludePropertiesDecorator}).
     *
     * @param properties nazwy własności do zachowania
     * @return ten budowniczy
     */
    public JsonTransformerBuilder include(String... properties) {
        return include(Arrays.asList(Objects.requireNonNull(properties, "properties")));
    }

    /**
     * Dodaje pozostawienie tylko podanych własności ({@link IncludePropertiesDecorator}).
     *
     * @param properties nazwy własności do zachowania
     * @return ten budowniczy
     */
    public JsonTransformerBuilder include(Collection<String> properties) {
        Set<String> names = copy(properties);
        steps.add(inner -> new IncludePropertiesDecorator(inner, names));
        return this;
    }

    /**
     * Dodaje usunięcie podanych własności ({@link ExcludePropertiesDecorator}).
     *
     * @param properties nazwy własności do usunięcia
     * @return ten budowniczy
     */
    public JsonTransformerBuilder exclude(String... properties) {
        return exclude(Arrays.asList(Objects.requireNonNull(properties, "properties")));
    }

    /**
     * Dodaje usunięcie podanych własności ({@link ExcludePropertiesDecorator}).
     *
     * @param properties nazwy własności do usunięcia
     * @return ten budowniczy
     */
    public JsonTransformerBuilder exclude(Collection<String> properties) {
        Set<String> names = copy(properties);
        steps.add(inner -> new ExcludePropertiesDecorator(inner, names));
        return this;
    }

    /**
     * Składa łańcuch dekoratorów. Bez żadnych kroków zwraca samą walidację
     * ({@link BaseJsonTransformer}).
     * <p>
     * Budowniczego można użyć ponownie: każde wywołanie tworzy nowy łańcuch.
     *
     * @return gotowa transformacja
     */
    public JsonTransformer build() {
        JsonTransformer result = new BaseJsonTransformer();
        for (Step step : steps) {
            result = step.wrap(result);
        }
        logger.debug("Zbudowano łańcuch z {} dekoratorów", steps.size());
        return result;
    }

    /**
     * Kopiuje nazwy własności, aby późniejsze zmiany kolekcji nie wpływały na budowniczego.
     *
     * @param properties nazwy własności
     * @return niemodyfikowalna kopia
     */
    private static Set<String> copy(Collection<String> properties) {
        Objects.requireNonNull(properties, "properties");
        return Collections.unmodifiableSet(new LinkedHashSet<>(properties));
    }
}