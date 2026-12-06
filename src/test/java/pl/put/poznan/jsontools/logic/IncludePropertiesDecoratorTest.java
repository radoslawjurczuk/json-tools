package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncludePropertiesDecoratorTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private JsonTransformer including(String... names) {
        return new IncludePropertiesDecorator(new BaseJsonTransformer(), Set.of(names));
    }

    private void assertSameJson(String expected, String actual) throws Exception {
        assertEquals(mapper.readTree(expected), mapper.readTree(actual));
    }

    @Test
    void keepsOnlyListedTopLevelProperties() throws Exception {
        assertSameJson("{\"a\":1,\"c\":3}", including("a", "c").transform("{\"a\":1,\"b\":2,\"c\":3}"));
    }

    @Test
    void filtersInsideKeptNestedObjects() throws Exception {
        String result = including("a", "b").transform("{\"a\":{\"b\":1,\"c\":2},\"d\":3}");

        assertSameJson("{\"a\":{\"b\":1}}", result);
    }

    @Test
    void filtersObjectsInsideArrays() throws Exception {
        String result = including("list", "a").transform("{\"list\":[{\"a\":1,\"b\":2},{\"b\":3}]}");

        assertSameJson("{\"list\":[{\"a\":1},{}]}", result);
    }

    @Test
    void dropsParentWhenOnlyNestedNameListed() throws Exception {
        assertSameJson("{}", including("id").transform("{\"address\":{\"id\":5}}"));
    }

    @Test
    void emptySetRemovesEverything() throws Exception {
        assertSameJson("{}", including().transform("{\"a\":1}"));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> including("a").transform("{a:1"));
    }
}
