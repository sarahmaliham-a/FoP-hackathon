package fsktm;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * The AI Emergency Helper. When an LLM API key is configured in
 * data/config.txt, every question is answered by the AI model (so any fire
 * safety question gets a generated answer). Without a key it falls back to
 * the built-in keyword rule table.
 *
 * config.txt line format (spaces around '=' allowed):
 *   ai_api_key = sk-...
 *   ai_api_url = https://api.example.com/v1/chat/completions
 *   ai_model   = model-name
 */
public class AIHelper {

    private HelperRule[] rules;
    private int ruleCount;
    private String apiKey = "";
    private String apiUrl = "";
    private String model = "";

    public AIHelper(String configPath) {
        this.rules = new HelperRule[16];
        this.ruleCount = 0;
        loadRules();
        loadConfig(configPath);
    }

    private void loadConfig(String path) {
        try {
            String[] lines = FileHandler.readLines(path);
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                int eq = line.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                if (key.equals("ai_api_key")) {
                    apiKey = val;
                } else if (key.equals("ai_api_url")) {
                    apiUrl = val;
                } else if (key.equals("ai_model")) {
                    model = val;
                }
            }
        } catch (FopException e) {
            // no config file: rules-only mode
        }
        System.out.println(apiKey.isEmpty()
                ? "AIHelper: no api key in " + path + " — using built-in rules."
                : "AIHelper: LLM enabled (" + model + ").");
    }

    private void loadRules() {
        addRule("water", "No. Water can conduct electricity and create a serious risk of electric shock. Keep away, raise the alarm and evacuate.");
        addRule("extinguisher|spread|pass", "No. Stop attempting to fight a spreading fire and evacuate immediately using a safe route.");
        addRule("lift|elevator", "Lifts may become unsafe during a fire emergency. Follow the designated emergency staircase or evacuation route.");
        addRule("missing|friend", "Do not re-enter the building. Inform emergency personnel at the assembly point.");
        addRule("detector|sprinkler", "A smoke detector only raises the alarm. It does not spray water.");
        addRule("smoke", "Smoke is toxic and rises to the ceiling. Stay low, keep clear of it and keep moving to the exit.");
        addRule("assembly|outside", "Keep walking clear of the building to the official Assembly Point and keep emergency vehicle lanes open.");
        addRule("hint|help|stuck|why", "Pick the action that protects people first and keeps you moving towards a safe exit.");
    }

    public void addRule(String keywordPattern, String answer) {
        if (ruleCount == rules.length) {
            HelperRule[] bigger = new HelperRule[ruleCount * 2];
            for (int i = 0; i < ruleCount; i++) {
                bigger[i] = rules[i];
            }
            rules = bigger;
        }
        rules[ruleCount] = new HelperRule(keywordPattern, answer);
        ruleCount++;
    }

    /** LLM answer when configured, rule-table fallback otherwise. */
    public String answer(String question, String context) {
        if (!apiKey.isEmpty() && !apiUrl.isEmpty()) {
            String reply = askModel(question, context);
            if (reply != null) {
                return sanitize(reply);
            }
        }
        return ruleAnswer(question);
    }

    /** Strips Markdown asterisks and repeats so replies stay plain, single-language text. */
    private String sanitize(String reply) {
        String clean = reply.replace("*", "").replace("•", "").trim();
        clean = clean.replaceAll("(?m)^#+\\s*", "");          // leading markdown headings
        clean = clean.replaceAll("\\s*\n\\s*", " ");          // collapse to one paragraph
        clean = clean.replaceAll("\\s{2,}", " ");
        return cutToMax(clean, 220);
    }

    /** Keeps replies short: trims at the last sentence end before maxChars. */
    private String cutToMax(String text, int maxChars) {
        if (text.length() <= maxChars) {
            return text;
        }
        String cut = text.substring(0, maxChars);
        int dot = Math.max(cut.lastIndexOf(". "), Math.max(cut.lastIndexOf("! "), cut.lastIndexOf("? ")));
        int end = (dot > 40) ? dot + 1 : cut.lastIndexOf(' ');
        return (end > 0 ? cut.substring(0, end) : cut).trim();
    }

    private String ruleAnswer(String question) {
        String q = question == null ? "" : question.toLowerCase();
        for (int i = 0; i < ruleCount; i++) {
            if (rules[i].matches(q)) {
                return rules[i].getAnswer();
            }
        }
        return "I can help with fire safety. Try asking about extinguishers, lifts, smoke or assembly points.";
    }

    /**
     * Calls an OpenAI-compatible chat completions endpoint with the JDK's
     * built-in HttpURLConnection. Returns null on any failure so callers
     * fall back to the rule table.
     */
    private String askModel(String question, String context) {
        try {
            String system = "You are the Emergency Helper in 'FSKTM: The Last Exit', "
                    + "a fire-evacuation training game set at FSKTM, Universiti Malaya. "
                    + "Answer ONLY fire safety, evacuation and emergency questions, "
                    + "very briefly (max 2 short sentences, under 200 characters) and in simple language. "
                    + "Always reply in the SAME language the user's question uses — Indonesian question gets an Indonesian reply, Tamil question gets a Tamil reply, English question gets an English reply. Reply in exactly one language, never mix languages in one answer. "
                    + "Do not use Markdown symbols such as asterisks (*) or bullet lists — plain sentences only. "
                    + (context.isEmpty() ? "" : "Current scene: " + context + ". ");
            String body = "{\"model\":\"" + model + "\",\"messages\":["
                    + "{\"role\":\"system\",\"content\":\"" + Json.escape(system) + "\"},"
                    + "{\"role\":\"user\",\"content\":\"" + Json.escape(question) + "\"}]}";

            HttpURLConnection conn = (HttpURLConnection) URI.create(apiUrl).toURL()
                    .openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(out.length);
            conn.getOutputStream().write(out);

            if (conn.getResponseCode() != 200) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            return extractContent(sb.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /** Pulls the first message content out of a chat-completions JSON reply. */
    private String extractContent(String json) {
        String marker = "\"content\":\"";
        int k = json.indexOf(marker);
        if (k < 0) {
            return null;
        }
        int start = k + marker.length();
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                i++;
                char n = json.charAt(i);
                if (n == 'n') {
                    sb.append('\n');
                } else if (n == '"') {
                    sb.append('"');
                } else if (n == '\\') {
                    sb.append('\\');
                } else {
                    sb.append(n);
                }
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    /** One keyword-pattern/answer pair in the fallback rule table. */
    private static class HelperRule {

        private String[] keywords;   // any keyword matching counts
        private String answer;

        HelperRule(String keywordPattern, String answer) {
            this.keywords = Challenge.split(keywordPattern, '|');
            this.answer = answer;
        }

        boolean matches(String lowercaseQuestion) {
            for (int i = 0; i < keywords.length; i++) {
                if (lowercaseQuestion.contains(keywords[i])) {
                    return true;
                }
            }
            return false;
        }

        String getAnswer() {
            return answer;
        }
    }
}
