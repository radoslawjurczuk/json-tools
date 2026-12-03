package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PropertyFilterDecoratorTest {

    private final ObjectMapper mapper = new ObjectMapper();

    /** Testowa podklasa: usuwa własności o nazwach z podanego zbioru. */
    private JsonTransformer removing(String... names) {
        return new PropertyFilterDecorator(new BaseJsonTransformer(), Set.of(names)) {
            @Override
            protected boolean keep(String name) {
                return !properties.contains(name);
            }
        };
    }

    private void assertSameJson(String expected, String actual) throws Exception {
        assertEquals(mapper.readTree(expected), mapper.readTree(actual));
    }

    @Test
    void filtersTopLevelProperty() throws Exception {
        assertSameJson("{\"a\":1}", removing("b").transform("{\"a\":1,\"b\":2}"));
    }

    @Test
    void filtersNestedObjects() throws Exception {
        String result = removing("c").transform("{\"a\":{\"b\":1,\"c\":2},\"c\":3}");

        assertSameJson("{\"a\":{\"b\":1}}", result);
    }

    @Test
    void filtersObjectsInsideArrays() throws Exception {
        String result = removing("b").transform("{\"list\":[{\"a\":1,\"b\":2},{\"b\":3}]}");

        assertSameJson("{\"list\":[{\"a\":1},{}]}", result);
    }

    @Test
    void filtersArrayAtRoot() throws Exception {
        assertSameJson("[{\"a\":1}]", removing("b").transform("[{\"a\":1,\"b\":2}]"));
    }

    @Test
    void returnsEmptyObjectWhenEverythingRemoved() throws Exception {
        assertSameJson("{}", removing("a", "b").transform("{\"a\":1,\"b\":2}"));
    }

    @Test
    void emptyPropertySetChangesNothing() throws Exception {
        String input = "{\"a\":{\"b\":[1,2]},\"c\":null}";

        assertSameJson(input, removing().transform(input));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> removing("a").transform(""));
        assertThrows(InvalidJsonException.class, () -> removing("a").transform("{a:1"));
    }
}
