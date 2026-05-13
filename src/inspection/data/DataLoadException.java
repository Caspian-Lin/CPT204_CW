package inspection.data;

/**
 * Exception thrown when a data file cannot be loaded or parsed.
 */
public class DataLoadException extends RuntimeException {

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}