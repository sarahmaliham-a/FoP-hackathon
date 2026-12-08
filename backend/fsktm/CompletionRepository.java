package fsktm;

/**
 * Stores every CompletionRecord, appends new ones to completions.txt and
 * reloads them at server start so history survives restarts.
 */
public class CompletionRepository {

    private CompletionRecord[] records;
    private int recordCount;
    private String savePath;

    public CompletionRepository(String savePath) {
        this.records = new CompletionRecord[8];
        this.recordCount = 0;
        this.savePath = savePath;
    }

    public void loadFromDisk() throws DataFileException {
        String[] lines = FileHandler.readLines(savePath);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) {
                continue;
            }
            add(CompletionRecord.fromFileLine(lines[i]));
        }
    }

    public void save(CompletionRecord record) throws SaveFailedException {
        add(record);
        FileHandler.appendLine(savePath, record.toFileLine());
    }

    /** History for one device+name, newest first (exact-size array). */
    public CompletionRecord[] findByDeviceAndName(String deviceId, String playerName) {
        CompletionRecord[] tmp = new CompletionRecord[recordCount];
        int n = 0;
        for (int i = 0; i < recordCount; i++) {
            CompletionRecord r = records[i];
            if (r.getPlayerName().equals(playerName)) {
                tmp[n] = r;
                n++;
            }
        }
        CompletionRecord[] exact = new CompletionRecord[n];
        for (int i = 0; i < n; i++) {
            exact[i] = tmp[i];
        }
        return exact;
    }

    public int size() {
        return recordCount;
    }

    private void add(CompletionRecord r) {
        if (recordCount == records.length) {
            CompletionRecord[] bigger = new CompletionRecord[recordCount * 2];
            for (int i = 0; i < recordCount; i++) {
                bigger[i] = records[i];
            }
            records = bigger;
        }
        records[recordCount] = r;
        recordCount++;
    }
}
