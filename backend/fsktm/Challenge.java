package fsktm;

/**
 * Abstract parent of every evacuation challenge. Subclasses differ in what
 * extra content they carry and how feedback is produced.
 *
 * File line format (challenges.txt):
 *   CHALLENGE|id|location|title|scenario|opt0;;opt1;;...|correctIndex|wrongExplanation
 */
public abstract class Challenge {

    public static final int MAX_OPTIONS = 6;

    protected int id;
    protected String location;
    protected String title;
    protected String scenario;
    protected String[] options;   // plain array, exact size
    protected int optionCount;
    protected int correctIndex;
    protected String wrongExplanation;

    protected Challenge(int id, String location, String title, String scenario,
                        String[] options, int correctIndex, String wrongExplanation) {
        this.id = id;
        this.location = location;
        this.title = title;
        this.scenario = scenario;
        this.options = new String[MAX_OPTIONS];
        this.optionCount = 0;
        for (int i = 0; i < options.length && i < MAX_OPTIONS; i++) {
            this.options[this.optionCount] = options[i];
            this.optionCount++;
        }
        this.correctIndex = correctIndex;
        this.wrongExplanation = wrongExplanation;
    }

    /** Builds a subclass instance from one parsed data-file line. */
    public static Challenge fromFileLine(String line) throws DataFileException {
        String[] p = split(line, '|');
        if (p.length != 8 || !p[0].equals("CHALLENGE")) {
            throw new DataFileException("Bad challenge line: " + line);
        }
        String[] opts = split(p[5], ';');
        if (opts.length < 2) {
            throw new DataFileException("Challenge needs at least 2 options: " + line);
        }
        if (!isInt(p[1]) || !isInt(p[6])) {
            throw new DataFileException("Non-numeric id or correctIndex: " + line);
        }
        int id = Integer.parseInt(p[1]);
        int correct = Integer.parseInt(p[6]);
        if (correct < 0 || correct >= opts.length) {
            throw new DataFileException("correctIndex out of range: " + line);
        }
        return new ScenarioChallenge(id, p[1], p[2], p[3], opts, correct, p[7]);
    }

    public int getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    public String getTitle() {
        return title;
    }

    public String getScenario() {
        return scenario;
    }

    public int getOptionCount() {
        return optionCount;
    }

    public String getOption(int i) throws InvalidChoiceException {
        if (i < 0 || i >= optionCount) {
            throw new InvalidChoiceException("Option " + i + " does not exist on challenge " + id);
        }
        return options[i];
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public boolean isCorrect(int choice) {
        return choice == correctIndex;
    }

    /** Feedback shown to the player after a choice. Overridden per subclass. */
    public String getFeedback(int choice) {
        if (isCorrect(choice)) {
            return "Correct. " + title + " handled safely.";
        }
        return wrongExplanation;
    }

    public String toFileLine() {
        StringBuilder sb = new StringBuilder("CHALLENGE|");
        sb.append(id).append('|').append(location).append('|').append(title)
          .append('|').append(scenario).append('|');
        for (int i = 0; i < optionCount; i++) {
            if (i > 0) {
                sb.append(";;");
            }
            sb.append(options[i]);
        }
        sb.append('|').append(correctIndex).append('|').append(wrongExplanation);
        return sb.toString();
    }

    // ---- helpers shared by file parsing (no java.util allowed) ----

    protected static String[] split(String s, char sep) {
        String[] parts = new String[64];
        int count = 0;
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == sep) {
                parts[count] = s.substring(start, i);
                count++;
                start = i + 1;
            }
        }
        parts[count] = s.substring(start);
        count++;
        String[] exact = new String[count];
        for (int i = 0; i < count; i++) {
            exact[i] = parts[i];
        }
        return exact;
    }

    protected static boolean isInt(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
