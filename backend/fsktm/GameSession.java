package fsktm;

/**
 * One player's run, identified by the (deviceId, playerName) pair so two
 * players with the same name on different devices never share a save, and
 * one device with two different names gets two separate saves.
 *
 * sessions.txt line format:
 *   SESS|deviceId|playerName|currentIndex|tries|finished|log
 * where log is challengeId:choiceIndex:tries entries joined by commas.
 */
public class GameSession {

    private String deviceId;
    private String playerName;
    private int currentIndex;      // route position of current challenge
    private int triesForCurrent;
    private boolean finished;
    private AnswerLog[] log;
    private int logCount;

    public GameSession(String deviceId, String playerName) {
        this.deviceId = deviceId;
        this.playerName = playerName;
        this.currentIndex = 0;
        this.triesForCurrent = 0;
        this.finished = false;
        this.log = new AnswerLog[16];
        this.logCount = 0;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTriesForCurrent() {
        return triesForCurrent;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean keyMatches(String deviceId, String playerName) {
        return this.deviceId.equals(deviceId) && this.playerName.equals(playerName);
    }

    public void recordAnswer(int challengeId, int choiceIndex, boolean correct) {
        if (logCount == log.length) {
            AnswerLog[] bigger = new AnswerLog[logCount * 2];
            for (int i = 0; i < logCount; i++) {
                bigger[i] = log[i];
            }
            log = bigger;
        }
        log[logCount] = new AnswerLog(challengeId, choiceIndex, correct, triesForCurrent);
        logCount++;
    }

    public void advance() {
        currentIndex++;
        triesForCurrent = 0;
        if (currentIndex >= 5) {   // route length; engine clamps via library
            finished = true;
        }
    }

    public void retry() {
        triesForCurrent++;
    }

    public void markFinished() {
        finished = true;
    }

    public int getWrongCount() {
        int wrong = 0;
        for (int i = 0; i < logCount; i++) {
            if (!log[i].isCorrect()) {
                wrong++;
            }
        }
        return wrong;
    }

    public AnswerLog[] getLog() {
        AnswerLog[] exact = new AnswerLog[logCount];
        for (int i = 0; i < logCount; i++) {
            exact[i] = log[i];
        }
        return exact;
    }

    public String toFileLine() {
        StringBuilder sb = new StringBuilder("SESS|");
        sb.append(deviceId).append('|').append(playerName).append('|')
          .append(currentIndex).append('|').append(triesForCurrent).append('|')
          .append(finished).append('|');
        for (int i = 0; i < logCount; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(log[i].toFileFragment());
        }
        return sb.toString();
    }

    /** Rebuilds a session from a sessions.txt line. */
    public static GameSession fromFileLine(String line) throws DataFileException {
        String[] p = Challenge.split(line, '|');
        if (p.length != 7 || !p[0].equals("SESS")) {
            throw new DataFileException("Bad session line: " + line);
        }
        GameSession s = new GameSession(p[1], p[2]);
        if (!Challenge.isInt(p[3]) || !Challenge.isInt(p[4])) {
            throw new DataFileException("Bad session numbers: " + line);
        }
        s.currentIndex = Integer.parseInt(p[3]);
        s.triesForCurrent = Integer.parseInt(p[4]);
        s.finished = p[5].equals("true");
        if (!p[6].isEmpty()) {
            String[] entries = Challenge.split(p[6], ',');
            for (int i = 0; i < entries.length; i++) {
                s.log[s.logCount] = AnswerLog.fromFileFragment(entries[i]);
                s.logCount++;
            }
        }
        return s;
    }
}
