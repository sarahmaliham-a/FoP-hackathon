package fsktm;

/**
 * A scene object that is itself dangerous (water near electrics, lifts...).
 * Inspecting it warns the player before they answer.
 */
public class HazardObject extends InspectableObject {

    private String dangerAdvice;   // extra warning revealed on inspect

    public HazardObject(String challengeId, String emoji, String name,
                        String description, String dangerAdvice) {
        super(emoji, name, description);
        this.dangerAdvice = dangerAdvice;
    }

    public String getDangerAdvice() {
        return dangerAdvice;
    }

    @Override
    public String describe() {
        return emoji + " " + name + " — " + description + " CAUTION: " + dangerAdvice;
    }
}
