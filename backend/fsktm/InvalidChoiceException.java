package fsktm;

/** Thrown when a chosen option number is outside the valid range. */
public class InvalidChoiceException extends FopException {

    public InvalidChoiceException(String message) {
        super(message);
    }
}
