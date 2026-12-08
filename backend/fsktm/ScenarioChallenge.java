package fsktm;

/**
 * A standard multiple-choice evacuation decision with a single safe action.
 * This is the only concrete challenge type in the current storyline, kept
 * subclassable so new challenge kinds can be added without touching callers.
 */
public class ScenarioChallenge extends Challenge {

    public ScenarioChallenge(int id, String location, String title, String scenario,
                             String[] options, int correctIndex, String wrongExplanation) {
        super(id, location, title, scenario, options, correctIndex, wrongExplanation);
    }

    @Override
    public String getFeedback(int choice) {
        if (isCorrect(choice)) {
            return "Correct. " + wrongExplanation.replace("Wrong choice would be: ", "");
        }
        return "Not safe. " + wrongExplanation;
    }
}
