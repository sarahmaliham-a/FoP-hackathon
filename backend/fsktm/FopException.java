package fsktm;

/**
 * Parent of every custom exception in this project, so handlers can catch
 * all project-specific failures with one type when needed.
 */
public abstract class FopException extends Exception {

    public FopException(String message) {
        super(message);
    }
}
