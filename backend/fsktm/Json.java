package fsktm;

/**
 * Minimal JSON helpers (no external library, and java.util is off-limits
 * anyway). Frontend sends small flat objects, which is all we need.
 */
public final class Json {

    private Json() {
    }

    /** Value of "key" as a string from a flat JSON object. */
    public static String getString(String json, String key) {
        String v = rawValue(json, key);
        if (v == null) {
            return "";
        }
        v = v.trim();
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
            v = v.substring(1, v.length() - 1);
        }
        return unescape(v);
    }

    /** Value of "key" as an int, 0 when missing or not numeric. */
    public static int getInt(String json, String key) {
        String v = rawValue(json, key);
        if (v == null) {
            return 0;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String rawValue(String json, String key) {
        String needle = "\"" + key + "\"";
        int k = json.indexOf(needle);
        if (k < 0) {
            return null;
        }
        int colon = json.indexOf(':', k + needle.length());
        if (colon < 0) {
            return null;
        }
        int start = colon + 1;
        // skip whitespace before the value
        while (start < json.length() && json.charAt(start) == ' ') {
            start++;
        }
        if (start < json.length() && json.charAt(start) == '"') {
            int end = start + 1;
            while (end < json.length()) {
                char c = json.charAt(end);
                if (c == '\\') {
                    end += 2;
                } else if (c == '"') {
                    break;
                } else {
                    end++;
                }
            }
            return json.substring(start, Math.min(end + 1, json.length()));
        }
        int end = start;
        for (; end < json.length(); end++) {
            char c = json.charAt(end);
            if (c == ',' || c == '}') {
                break;
            }
        }
        return json.substring(start, end);
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                i++;
                char n = s.charAt(i);
                if (n == 'n') {
                    sb.append('\n');
                } else if (n == 't') {
                    sb.append('\t');
                } else if (n == '"') {
                    sb.append('"');
                } else if (n == '\\') {
                    sb.append('\\');
                } else {
                    sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Escapes a string for embedding inside a JSON response. */
    public static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') {
                sb.append('\\').append(c);
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                // drop
            } else if (c == '\t') {
                sb.append("\\t");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
