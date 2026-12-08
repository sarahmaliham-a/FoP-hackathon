package fsktm;

/** Thrown when a player name is blank or longer than the 30-char limit. */
public class InvalidNameException extends FopException {

    public InvalidNameException(String message) {
        super(message);
    }
}
