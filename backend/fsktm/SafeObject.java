package fsktm;

/**
 * A scene object that is part of the safe route (extinguisher, exit sign...).
 * Inspecting it confirms it is useful.
 */
public class SafeObject extends InspectableObject {

    public SafeObject(String challengeId, String emoji, String name, String description) {
        super(emoji, name, description);
    }

    @Override
    public String describe() {
        return emoji + " " + name + " — " + description;
    }
}
