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

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class JsonToolsController {
    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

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
}
