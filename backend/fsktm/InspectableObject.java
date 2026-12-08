package fsktm;

/**
 * Abstract parent of clickable scene objects the player can inspect before
 * answering a challenge.
 *
 * File line format (inspectables.txt):
 *   INSPECTABLE|challengeId|emoji|name|description|type|extra
 * where type is HAZARD or SAFE and extra is dangerAdvice for HAZARD, '-' for SAFE.
 */
public abstract class InspectableObject {

    protected String emoji;
    protected String name;
    protected String description;

    protected InspectableObject(String emoji, String name, String description) {
        this.emoji = emoji;
        this.name = name;
        this.description = description;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /** What the player sees after clicking the object. Overridden per subclass. */
    public abstract String describe();

    /** Builds a subclass instance from one parsed data-file line. */
    public static InspectableObject fromFileLine(String line) throws DataFileException {
        String[] p = Challenge.split(line, '|');
        if (p.length != 7 || !p[0].equals("INSPECTABLE")) {
            throw new DataFileException("Bad inspectable line: " + line);
        }
        if (p[5].equals("HAZARD")) {
            return new HazardObject(p[1], p[2], p[3], p[4], p[6]);
        }
        if (p[5].equals("SAFE")) {
            return new SafeObject(p[1], p[2], p[3], p[4]);
        }
        throw new DataFileException("Unknown inspectable type '" + p[5] + "': " + line);
    }
}
