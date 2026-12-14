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

import java.util.List;
import java.util.Locale;

import pl.put.poznan.jsontools.logic.LineDifference;
import pl.put.poznan.jsontools.logic.TextComparator;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class JsonToolsController {
    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);
    private final TextComparator comparator = new TextComparator();

    @PostMapping("/minify")
    public String minify(@RequestBody String json) {
        logger.info("POST /api/minify");
        return new JsonTransformerBuilder().minify().build().transform(json);
    }

    @PostMapping("/pretty")
    public String pretty(@RequestBody String json) {
        logger.info("POST /api/pretty");
        return new JsonTransformerBuilder().prettyPrint().build().transform(json);
    }

    @PostMapping("/include")
    public String include(@RequestBody String json, @RequestParam List<String> properties) {
        logger.info("POST /api/include, własności: {}", properties);
        return new JsonTransformerBuilder().include(properties).build().transform(json);
    }

    @PostMapping("/exclude")
    public String exclude(@RequestBody String json, @RequestParam List<String> properties) {
        logger.info("POST /api/exclude, własności: {}", properties);
        return new JsonTransformerBuilder().exclude(properties).build().transform(json);
    }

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
    @PostMapping("/compare")
    public List<LineDifference> compare(@RequestBody CompareRequest request) {
        logger.info("POST /api/compare");
        return comparator.compare(request.getFirst(), request.getSecond());
    }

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
            default:
                throw new IllegalArgumentException("Nieznana operacja: '" + op.getType()
                        + "' (dozwolone: minify, pretty, include, exclude)");
        }
    }

    private List<String> requireProperties(String type, List<String> props) {
        if (props == null || props.isEmpty()) {
            throw new IllegalArgumentException("Operacja '" + type + "' wymaga listy własności");
        }
        return props;
    }
}
