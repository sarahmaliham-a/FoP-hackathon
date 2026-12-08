package fsktm;

/** Thrown when a challenge id is requested that the library does not hold. */
public class ChallengeNotFoundException extends FopException {

    public ChallengeNotFoundException(String message) {
        super(message);
    }
}
