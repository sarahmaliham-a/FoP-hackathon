package fsktm;

/**
 * One recorded decision inside a session.
 * File fragment format: challengeId:choiceIndex:correct:tries
 */
public class AnswerLog {

    private int challengeId;
    private int choiceIndex;
    private boolean correct;
    private int tries;

    public AnswerLog(int challengeId, int choiceIndex, boolean correct, int tries) {
        this.challengeId = challengeId;
        this.choiceIndex = choiceIndex;
        this.correct = correct;
        this.tries = tries;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public int getChoiceIndex() {
        return choiceIndex;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getTries() {
        return tries;
    }

    public String toFileFragment() {
        return challengeId + ":" + choiceIndex + ":" + correct + ":" + tries;
    }

    public static AnswerLog fromFileFragment(String frag) throws DataFileException {
        String[] p = Challenge.split(frag, ':');
        if (p.length != 4 || !Challenge.isInt(p[0]) || !Challenge.isInt(p[1])
                || !Challenge.isInt(p[3])) {
            throw new DataFileException("Bad answer fragment: " + frag);
        }
        return new AnswerLog(Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                p[2].equals("true"), Integer.parseInt(p[3]));
    }
}
