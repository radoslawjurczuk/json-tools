package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTransformerBuilderTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private void assertSameJson(String expected, String actual) throws Exception {
        assertEquals(mapper.readTree(expected), mapper.readTree(actual));
    }

    @Test
    void emptyBuilderOnlyValidates() {
        JsonTransformer t = new JsonTransformerBuilder().build();

        assertTrue(t instanceof BaseJsonTransformer);
        assertEquals("{ \"a\" : 1 }", t.transform("{ \"a\" : 1 }"));
    }

    @Test
    void excludeThenPrettyPrint() throws Exception {
        String result = new JsonTransformerBuilder()
                .exclude("password")
                .prettyPrint()
                .build()
                .transform("{\"login\":\"jan\",\"password\":\"tajne\"}");

        assertSameJson("{\"login\":\"jan\"}", result);
        assertTrue(result.contains("\n"), "wynik powinien być sformatowany w wielu liniach");
    }

    @Test
    void includeAndExcludeAreAppliedInOrder() throws Exception {
        String result = new JsonTransformerBuilder()
                .include("a", "b", "c")
                .exclude("b")
                .build()
                .transform("{\"a\":1,\"b\":2,\"c\":3,\"d\":4}");

        assertSameJson("{\"a\":1,\"c\":3}", result);
    }

    @Test
    void prettyPrintThenMinifyGivesOneLine() {
        String result = new JsonTransformerBuilder()
                .prettyPrint()
                .minify()
                .build()
                .transform("{ \"a\" : [ 1, 2 ] }");

        assertEquals("{\"a\":[1,2]}", result);
    }

    @Test
    void builtChainReportsInvalidJson() {
        JsonTransformer t = new JsonTransformerBuilder().exclude("a").prettyPrint().build();

        assertThrows(InvalidJsonException.class, () -> t.transform("{a:1"));
        assertThrows(InvalidJsonException.class, () -> t.transform(""));
    }
}