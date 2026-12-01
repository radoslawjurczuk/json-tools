package pl.put.poznan.jsontools.logic;

/**
 * Wyjątek zgłaszany, gdy przekazany tekst nie jest poprawnym dokumentem JSON.
 * <p>
 * Warstwa REST zamienia go na odpowiedź HTTP 400 z opisem błędu.
 */
public class InvalidJsonException extends RuntimeException {

    /** Wersja klasy na potrzeby serializacji. */
    private static final long serialVersionUID = 1L;

    /**
     * Tworzy wyjątek z opisem i przyczyną.
     *
     * @param message opis błędu czytelny dla użytkownika
     * @param cause   pierwotny wyjątek parsera (może być {@code null})
     */
    public InvalidJsonException(String message, Throwable cause) {
        super(message, cause);
    }
}