package fsktm;

/** Thrown when a data file is missing or a line does not match its format. */
public class DataFileException extends FopException {

    public DataFileException(String message) {
        super(message);
    }
}
