package fsktm;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Text-file I/O utility. All persistence in this project goes through this
 * class so that file formats live in one place.
 */
public final class FileHandler {

    private FileHandler() {
    }

    /** Reads every line of a text file into a plain array of strings. */
    public static String[] readLines(String path) throws DataFileException {
        String[] lines = new String[16];
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (count == lines.length) {
                    String[] bigger = new String[lines.length * 2];
                    for (int i = 0; i < count; i++) {
                        bigger[i] = lines[i];
                    }
                    lines = bigger;
                }
                lines[count] = line;
                count++;
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read data file: " + path);
        }
        String[] exact = new String[count];
        for (int i = 0; i < count; i++) {
            exact[i] = lines[i];
        }
        return exact;
    }

    /** Overwrites a text file with the given lines (one per element). */
    public static void writeLines(String path, String[] lines) throws SaveFailedException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            for (int i = 0; i < lines.length; i++) {
                bw.write(lines[i]);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveFailedException("Cannot write data file: " + path);
        }
    }

    /** Appends a single line to a text file, creating it if it does not exist. */
    public static void appendLine(String path, String line) throws SaveFailedException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            throw new SaveFailedException("Cannot append to data file: " + path);
        }
    }
}
