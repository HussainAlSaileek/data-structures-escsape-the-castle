/**
 * Thrown when a castle file cannot be read or does not follow the expected format.
 */
public class InvalidCastleFileException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidCastleFileException(String message) {
        super(message);
    }

    public InvalidCastleFileException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
    }
}
