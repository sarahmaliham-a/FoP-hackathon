package fsktm;

/**
 * A completed run. Appended to completions.txt when a player finishes.
 *
 * completions.txt line format:
 *   DONE|deviceId|playerName|time|wrongCount|log
 * where log uses AnswerLog fragments joined by commas.
 */
public class CompletionRecord {

    private String deviceId;
    private String playerName;
    private String time;
    private int wrongCount;
    private AnswerLog[] log;
    private int logCount;

    public CompletionRecord(String deviceId, String playerName, String time,
                            int wrongCount, AnswerLog[] log) {
        this.deviceId = deviceId;
        this.playerName = playerName;
        this.time = time;
        this.wrongCount = wrongCount;
        this.log = log;
        this.logCount = log.length;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public String toFileLine() {
        StringBuilder sb = new StringBuilder("DONE|");
        sb.append(deviceId).append('|').append(playerName).append('|')
          .append(time).append('|').append(wrongCount).append('|');
        for (int i = 0; i < logCount; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(log[i].toFileFragment());
        }
        return sb.toString();
    }

    /** The .txt download the frontend offers the player at the end. */
    public String toTxtReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("FSKTM: THE LAST EXIT - COMPLETION RECORD\n");
        sb.append("Player: ").append(playerName).append('\n');
        sb.append("Result: SURVIVED\n");
        sb.append("Time: ").append(time).append('\n');
        sb.append("Wrong answers: ").append(wrongCount).append('\n');
        for (int i = 0; i < logCount; i++) {
            sb.append("Decision ").append(i + 1).append(" (challenge ")
              .append(log[i].getChallengeId()).append("): ")
              .append(log[i].getTries()).append(" tries\n");
        }
        return sb.toString();
    }

    public static CompletionRecord fromFileLine(String line) throws DataFileException {
        String[] p = Challenge.split(line, '|');
        if (p.length != 6 || !p[0].equals("DONE") || !Challenge.isInt(p[4])) {
            throw new DataFileException("Bad completion line: " + line);
        }
        AnswerLog[] log;
        if (p[5].isEmpty()) {
            log = new AnswerLog[0];
        } else {
            String[] frags = Challenge.split(p[5], ',');
            log = new AnswerLog[frags.length];
            for (int i = 0; i < frags.length; i++) {
                log[i] = AnswerLog.fromFileFragment(frags[i]);
            }
        }
        return new CompletionRecord(p[1], p[2], p[3], Integer.parseInt(p[4]), log);
    }
}
