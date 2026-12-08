package fsktm;

/**
 * Holds every Challenge in play order plus the inspectable objects per
 * challenge. Plain arrays with counters only — no java.util collections.
 */
public class ChallengeLibrary {

    private Challenge[] challenges;
    private int challengeCount;

    private int[] challengeIdOfInspectable;   // parallel arrays
    private InspectableObject[] inspectables;
    private int inspectableCount;

    public ChallengeLibrary() {
        this.challenges = new Challenge[8];
        this.challengeCount = 0;
        this.challengeIdOfInspectable = new int[16];
        this.inspectables = new InspectableObject[16];
        this.inspectableCount = 0;
    }

    /** Loads challenges.txt and inspectables.txt, restoring full state. */
    public void loadFromFiles(String challengePath, String inspectablePath)
            throws DataFileException {
        String[] lines = FileHandler.readLines(challengePath);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) {
                continue;
            }
            addChallenge(Challenge.fromFileLine(lines[i]));
        }
        String[] objLines = FileHandler.readLines(inspectablePath);
        for (int i = 0; i < objLines.length; i++) {
            if (objLines[i].trim().isEmpty()) {
                continue;
            }
            InspectableObject obj = InspectableObject.fromFileLine(objLines[i]);
            // parse the challenge id from the line prefix "INSPECTABLE|id|..."
            String[] p = Challenge.split(objLines[i], '|');
            addInspectable(Integer.parseInt(p[1]), obj);
        }
    }

    public void addChallenge(Challenge c) {
        if (challengeCount == challenges.length) {
            Challenge[] bigger = new Challenge[challengeCount * 2];
            for (int i = 0; i < challengeCount; i++) {
                bigger[i] = challenges[i];
            }
            challenges = bigger;
        }
        challenges[challengeCount] = c;
        challengeCount++;
    }

    public void addInspectable(int challengeId, InspectableObject obj) {
        if (inspectableCount == inspectables.length) {
            int[] biggerIds = new int[inspectableCount * 2];
            InspectableObject[] biggerObjs = new InspectableObject[inspectableCount * 2];
            for (int i = 0; i < inspectableCount; i++) {
                biggerIds[i] = challengeIdOfInspectable[i];
                biggerObjs[i] = inspectables[i];
            }
            challengeIdOfInspectable = biggerIds;
            inspectables = biggerObjs;
        }
        challengeIdOfInspectable[inspectableCount] = challengeId;
        inspectables[inspectableCount] = obj;
        inspectableCount++;
    }

    /** Challenge by id, throwing the custom exception when absent. */
    public Challenge getById(int id) throws ChallengeNotFoundException {
        for (int i = 0; i < challengeCount; i++) {
            if (challenges[i].getId() == id) {
                return challenges[i];
            }
        }
        throw new ChallengeNotFoundException("No challenge with id " + id);
    }

    /** Challenges belong to the route in the order they were loaded. */
    public Challenge getByOrder(int order) throws ChallengeNotFoundException {
        if (order < 0 || order >= challengeCount) {
            throw new ChallengeNotFoundException("No challenge at route position " + order);
        }
        return challenges[order];
    }

    /** Inspectable objects belonging to one challenge, as an exact-size array. */
    public InspectableObject[] getInspectablesFor(int challengeId) {
        int n = 0;
        for (int i = 0; i < inspectableCount; i++) {
            if (challengeIdOfInspectable[i] == challengeId) {
                n++;
            }
        }
        InspectableObject[] result = new InspectableObject[n];
        int k = 0;
        for (int i = 0; i < inspectableCount; i++) {
            if (challengeIdOfInspectable[i] == challengeId) {
                result[k] = inspectables[i];
                k++;
            }
        }
        return result;
    }

    public int size() {
        return challengeCount;
    }
}
