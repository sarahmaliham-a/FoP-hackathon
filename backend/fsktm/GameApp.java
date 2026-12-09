package fsktm;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entry point. Starts an HTTP server on port 8000 exposing the four/five API
 * endpoints the frontend script.js calls via fetch(). Uses only the JDK's
 * built-in com.sun.net.httpserver — no external libraries.
 *
 * Endpoints (all POST, JSON in / JSON out):
 *   /register  {deviceId, name}            -> session state (resume or new)
 *   /answer    {deviceId, name, choice}    -> correct?, feedback, next state
 *   /helper    {question}                  -> helper reply
 *   /save      {deviceId, name, time}      -> completion stored, txt content
 */
public class GameApp {

    private static final int PORT = 8000;
    /** Data files live in the repo root's data/ folder, regardless of the
     *  working directory the server is launched from. */
    private static final String DATA_DIR = resolveDataDir();

    private static String resolveDataDir() {
        Path local = Path.of("data", "challenges.txt");
        if (Files.exists(local)) {
            return "data";
        }
        return Path.of("..", "data").toString();
    }

    private ChallengeLibrary library;
    private SessionManager sessionMgr;
    private CompletionRepository completionRepo;
    private AIHelper helper;

    public static void main(String[] args) throws IOException {
        new GameApp().start();
    }

    public void start() throws IOException {
        library = new ChallengeLibrary();
        sessionMgr = new SessionManager(DATA_DIR + "/sessions.txt");
        completionRepo = new CompletionRepository(DATA_DIR + "/completions.txt");
        helper = new AIHelper(DATA_DIR + "/config.txt");

        try {
            library.loadFromFiles(DATA_DIR + "/challenges.txt",
                    DATA_DIR + "/inspectables.txt");
            sessionMgr.loadFromDisk();
            completionRepo.loadFromDisk();
        } catch (FopException e) {
            System.out.println("Startup data problem: " + e.getMessage());
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/register", ex -> handle(ex, this::handleRegister));
        server.createContext("/answer", ex -> handle(ex, this::handleAnswer));
        server.createContext("/helper", ex -> handle(ex, this::handleHelper));
        server.createContext("/save", ex -> handle(ex, this::handleSave));
        server.setExecutor(null);   // default single-threaded executor
        server.start();
        System.out.println("FSKTM: The Last Exit backend running on http://localhost:"
                + PORT + " (" + library.size() + " challenges loaded)");
    }

    // ---- endpoint handlers -------------------------------------------------

    private void handleRegister(String body, StringBuilder out) {
        String deviceId = Json.getString(body, "deviceId");
        String name = Json.getString(body, "name");
        try {
            GameSession s = sessionMgr.findOrCreate(deviceId, name);
            out.append("{\"ok\":true,\"resumed\":").append(s.getCurrentIndex() > 0)
               .append(",\"currentIndex\":").append(s.getCurrentIndex())
               .append(",\"tries\":").append(s.getTriesForCurrent())
               .append(",\"log\":[");
            AnswerLog[] lg = s.getLog();
            boolean first = true;
            for (int i = 0; i < lg.length; i++) {
                if (lg[i].isCorrect()) {
                    if (!first) {
                        out.append(',');
                    }
                    first = false;
                    out.append("{\"id\":").append(lg[i].getChallengeId())
                       .append(",\"tries\":").append(lg[i].getTries()).append('}');
                }
            }
            out.append("]}");
        } catch (FopException e) {
            replyError(out, e);
        }
    }

    private void handleAnswer(String body, StringBuilder out) {
        String deviceId = Json.getString(body, "deviceId");
        String name = Json.getString(body, "name");
        int choice = Json.getInt(body, "choice");
        try {
            GameSession s = sessionMgr.findOrCreate(deviceId, name);
            Challenge c = library.getByOrder(s.getCurrentIndex());
            int safeChoice = clampChoice(c, choice);
            boolean correct = c.isCorrect(safeChoice);
            String feedback = c.getFeedback(safeChoice);
            s.recordAnswer(c.getId(), safeChoice, correct);
            if (correct) {
                s.advance();
            } else {
                s.retry();
            }
            sessionMgr.persistAll();
            boolean done = s.isFinished();
            out.append("{\"ok\":true,\"correct\":").append(correct)
               .append(",\"feedback\":\"").append(Json.escape(feedback)).append('"')
               .append(",\"finished\":").append(done)
               .append(",\"currentIndex\":").append(s.getCurrentIndex()).append('}');
        } catch (FopException e) {
            replyError(out, e);
        }
    }

    private void handleHelper(String body, StringBuilder out) {
        String question = Json.getString(body, "question");
        String reply = helper.answer(question, "");
        out.append("{\"ok\":true,\"reply\":\"").append(Json.escape(reply)).append("\"}");
    }

    private void handleSave(String body, StringBuilder out) {
        String deviceId = Json.getString(body, "deviceId");
        String name = Json.getString(body, "name");
        String time = Json.getString(body, "time");
        try {
            GameSession s = sessionMgr.findOrCreate(deviceId, name);
            s.markFinished();
            CompletionRecord rec = new CompletionRecord(deviceId, name, time,
                    s.getWrongCount(), s.getLog());
            completionRepo.save(rec);
            sessionMgr.removeFinished();
            out.append("{\"ok\":true,\"txt\":\"")
               .append(Json.escape(rec.toTxtReport())).append("\"}");
        } catch (FopException e) {
            replyError(out, e);
        }
    }

    // ---- plumbing -----------------------------------------------------------

    private interface Endpoint {
        void handle(String body, StringBuilder out);
    }

    private void handle(HttpExchange ex, Endpoint endpoint) throws IOException {
        // CORS: frontend runs on its own origin (e.g. localhost:5500)
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "POST, OPTIONS");
        if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            ex.sendResponseHeaders(204, -1);
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder();
        endpoint.handle(body, out);
        byte[] bytes = out.toString().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void replyError(StringBuilder out, FopException e) {
        out.append("{\"ok\":false,\"error\":\"").append(Json.escape(e.getMessage()))
           .append("\"}");
    }

    private int clampChoice(Challenge c, int choice) {
        if (choice < 0) {
            return 0;
        }
        if (choice >= c.getOptionCount()) {
            return c.getOptionCount() - 1;
        }
        return choice;
    }
}
