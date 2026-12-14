package pl.put.poznan.jsontools.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punkt startowy aplikacji JSON tools.
 * <p>
 * Uruchamia serwer Spring Boot, który udostępnia REST API (pakiet {@code rest}).
 * Cała logika przetwarzania znajduje się w pakiecie {@code logic}.
 */
@SpringBootApplication(scanBasePackages = {"pl.put.poznan.jsontools"})
public class JsonToolsApplication {
    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(JsonToolsApplication.class);

    /**
     * Uruchamia aplikację.
     *
     * @param args argumenty wiersza poleceń przekazywane do Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(JsonToolsApplication.class, args);
        logger.info("Aplikacja JSON tools uruchomiona");
    }
}