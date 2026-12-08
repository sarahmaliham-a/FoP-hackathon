package fsktm;

/**
 * Keeps every unfinished session so a player can resume, plus lookup by the
 * (deviceId, playerName) key. Mirrors everything to sessions.txt so unfinished
 * runs survive a server restart.
 */
public class SessionManager {

    private GameSession[] sessions;
    private int sessionCount;
    private String savePath;

    public SessionManager(String savePath) {
        this.sessions = new GameSession[8];
        this.sessionCount = 0;
        this.savePath = savePath;
    }

    /** Loads unfinished sessions from sessions.txt at server start. */
    public void loadFromDisk() throws DataFileException {
        String[] lines = FileHandler.readLines(savePath);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) {
                continue;
            }
            GameSession s = GameSession.fromFileLine(lines[i]);
            if (!s.isFinished()) {
                add(s);
            }
        }
    }

    /** Finds the session for this device+name, creating a fresh one if none. */
    public GameSession findOrCreate(String deviceId, String playerName)
            throws InvalidNameException {
        validateName(playerName);
        for (int i = 0; i < sessionCount; i++) {
            if (sessions[i].keyMatches(deviceId, playerName)) {
                return sessions[i];
            }
        }
        GameSession s = new GameSession(deviceId, playerName);
        add(s);
        try {
            persistAll();
        } catch (SaveFailedException e) {
            // session still exists in memory; saving can be retried later
        }
        return s;
    }

    /** True when this device+name already has an unfinished run on disk. */
    public boolean hasUnfinished(String deviceId, String playerName) {
        for (int i = 0; i < sessionCount; i++) {
            if (sessions[i].keyMatches(deviceId, playerName)) {
                return true;
            }
        }
        return false;
    }

    public void validateName(String name) throws InvalidNameException {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidNameException("Name must not be empty.");
        }
        if (trimmed.length() > 30) {
            throw new InvalidNameException("Name must be 30 characters or fewer.");
        }
    }

    /** Rewrites sessions.txt with every unfinished session. */
    public void persistAll() throws SaveFailedException {
        String[] lines = new String[sessionCount];
        int n = 0;
        for (int i = 0; i < sessionCount; i++) {
            if (!sessions[i].isFinished()) {
                lines[n] = sessions[i].toFileLine();
                n++;
            }
        }
        String[] exact = new String[n];
        for (int i = 0; i < n; i++) {
            exact[i] = lines[i];
        }
        FileHandler.writeLines(savePath, exact);
    }

    /** Drops finished sessions from memory and disk. */
    public void removeFinished() throws SaveFailedException {
        int k = 0;
        for (int i = 0; i < sessionCount; i++) {
            if (!sessions[i].isFinished()) {
                sessions[k] = sessions[i];
                k++;
            }
        }
        sessionCount = k;
        persistAll();
    }

    private void add(GameSession s) {
        if (sessionCount == sessions.length) {
            GameSession[] bigger = new GameSession[sessionCount * 2];
            for (int i = 0; i < sessionCount; i++) {
                bigger[i] = sessions[i];
            }
            sessions = bigger;
        }
        sessions[sessionCount] = s;
        sessionCount++;
    }
}
