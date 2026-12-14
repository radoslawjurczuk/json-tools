package pl.put.poznan.jsontools.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.put.poznan.jsontools.logic.InvalidJsonException;

import java.util.Collections;
import java.util.Map;

/**
 * Zamienia błędy użytkownika na odpowiedzi HTTP 400 z treścią
 * {@code {"error": "opis błędu"}}.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    /** Logger tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(RestExceptionHandler.class);

    /**
     * Niepoprawny JSON na wejściu.
     *
     * @param e zgłoszony wyjątek
     * @return odpowiedź 400
     */
    @ExceptionHandler(InvalidJsonException.class)
    public ResponseEntity<Map<String, String>> invalidJson(InvalidJsonException e) {
        return badRequest(e.getMessage());
    }

    /**
     * Niepoprawne parametry operacji (np. nieznana operacja).
     *
     * @param e zgłoszony wyjątek
     * @return odpowiedź 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> illegalArgument(IllegalArgumentException e) {
        return badRequest(e.getMessage());
    }

    /**
     * Brak ciała żądania albo ciało, którego nie da się odczytać.
     *
     * @param e zgłoszony wyjątek
     * @return odpowiedź 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> unreadable(HttpMessageNotReadableException e) {
        return badRequest("Niepoprawne lub puste ciało żądania");
    }

    /**
     * Brak wymaganego parametru zapytania (np. {@code properties}).
     *
     * @param e zgłoszony wyjątek
     * @return odpowiedź 400
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> missingParameter(MissingServletRequestParameterException e) {
        return badRequest("Brak wymaganego parametru: " + e.getParameterName());
    }

    /**
     * Buduje odpowiedź HTTP 400 z opisem błędu w formacie JSON.
     *
     * @param message opis błędu dla użytkownika
     * @return odpowiedź 400 z treścią {@code {"error": "..."}}
     */
    private ResponseEntity<Map<String, String>> badRequest(String message) {
        logger.info("Odrzucono żądanie (400): {}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Collections.singletonMap("error", message));
    }
}