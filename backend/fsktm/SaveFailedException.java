package fsktm;

/** Thrown when writing or appending to a data file fails. */
public class SaveFailedException extends FopException {

    public SaveFailedException(String message) {
        super(message);
    }
}
