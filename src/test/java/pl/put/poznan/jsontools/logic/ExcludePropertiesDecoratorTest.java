package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExcludePropertiesDecoratorTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private JsonTransformer excluding(String... names) {
        return new ExcludePropertiesDecorator(new BaseJsonTransformer(), Set.of(names));
    }

    private void assertSameJson(String expected, String actual) throws Exception {
        assertEquals(mapper.readTree(expected), mapper.readTree(actual));
    }

    @Test
    void removesListedTopLevelProperties() throws Exception {
        assertSameJson("{\"b\":2}", excluding("a", "c").transform("{\"a\":1,\"b\":2,\"c\":3}"));
    }

    @Test
    void removesPropertyInNestedObjects() throws Exception {
        String result = excluding("password").transform(
                "{\"user\":{\"name\":\"Jan\",\"password\":\"x\"},\"password\":\"y\"}");

        assertSameJson("{\"user\":{\"name\":\"Jan\"}}", result);
    }

    @Test
    void removesPropertyFromObjectsInsideArrays() throws Exception {
        String result = excluding("id").transform("{\"list\":[{\"id\":1,\"v\":\"a\"},{\"id\":2,\"v\":\"b\"}]}");

        assertSameJson("{\"list\":[{\"v\":\"a\"},{\"v\":\"b\"}]}", result);
    }

    @Test
    void keepsShapeOfRemainingData() throws Exception {
        String input = "{\"a\":[1,2.50,{\"b\":null}],\"c\":true,\"d\":\"tekst\",\"x\":0}";

        assertSameJson("{\"a\":[1,2.50,{\"b\":null}],\"c\":true,\"d\":\"tekst\"}",
                excluding("x").transform(input));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> excluding("a").transform("{a:1"));
        assertThrows(InvalidJsonException.class, () -> excluding("a").transform(""));
    }
}